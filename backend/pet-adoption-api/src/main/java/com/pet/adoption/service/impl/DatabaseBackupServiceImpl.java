package com.pet.adoption.service.impl;

import com.pet.adoption.dto.DatabaseBackupDTO;
import com.pet.adoption.entity.DatabaseBackup;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.DatabaseBackupRepository;
import com.pet.adoption.service.DatabaseBackupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DatabaseBackupServiceImpl implements DatabaseBackupService {

    private final DatabaseBackupRepository backupRepository;
    private final DataSource dataSource;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.datasource.password}")
    private String datasourcePassword;

    @Value("${file.upload-path}")
    private String uploadPath;

    @Override
    @Transactional
    public DatabaseBackupDTO createBackup(Long operatorId, String operatorName) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "pet_adoption_backup_" + timestamp + ".sql";

        Path backupDir = Paths.get(uploadPath, "backups");
        try {
            Files.createDirectories(backupDir);
        } catch (IOException e) {
            throw new BusinessException("创建备份目录失败: " + e.getMessage());
        }

        Path filePath = backupDir.resolve(fileName);
        String dbName = extractDatabaseName(datasourceUrl);

        try {
            // 首先尝试使用mysqldump
            if (tryMysqldumpBackup(filePath, dbName)) {
                log.info("使用mysqldump成功创建备份");
            } else {
                // mysqldump失败，使用JDBC方式备份
                log.info("mysqldump不可用，使用JDBC方式备份");
                generateJDBCBackup(filePath, dbName);
            }
        } catch (Exception e) {
            log.error("数据库备份失败: {}", e.getMessage());
            throw new BusinessException("数据库备份失败: " + e.getMessage());
        }

        // 检查文件是否创建成功
        if (!filePath.toFile().exists() || filePath.toFile().length() == 0) {
            throw new BusinessException("数据库备份失败: 无法生成备份文件");
        }

        long fileSize = filePath.toFile().length();

        DatabaseBackup backup = new DatabaseBackup();
        backup.setFileName(fileName);
        backup.setFilePath(filePath.toString());
        backup.setFileSize(fileSize);
        backup.setOperatorId(operatorId);
        backup.setOperatorName(operatorName);
        backup.setStatus("SUCCESS");

        DatabaseBackup saved = backupRepository.save(backup);
        return toDTO(saved);
    }

    /**
     * 尝试使用mysqldump命令备份数据库
     */
    private boolean tryMysqldumpBackup(Path filePath, String dbName) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "mysqldump",
                    "-u" + datasourceUsername,
                    "-p" + datasourcePassword,
                    "--databases", dbName,
                    "--result-file=" + filePath.toString()
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                log.debug("mysqldump: {}", line);
            }

            int exitCode = process.waitFor();
            return exitCode == 0 && filePath.toFile().exists() && filePath.toFile().length() > 0;
        } catch (Exception e) {
            log.warn("mysqldump执行失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 使用JDBC方式生成完整的数据库备份
     */
    private void generateJDBCBackup(Path filePath, String dbName) throws IOException, SQLException {
        StringBuilder sql = new StringBuilder();

        // 添加文件头
        sql.append("-- ============================================\n");
        sql.append("-- 宠物救助领养平台 数据库完整备份\n");
        sql.append("-- 备份时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sql.append("-- 数据库: ").append(dbName).append("\n");
        sql.append("-- 备份方式: JDBC导出\n");
        sql.append("-- ============================================\n\n");
        sql.append("SET NAMES utf8mb4;\n");
        sql.append("SET FOREIGN_KEY_CHECKS = 0;\n\n");

        try (Connection conn = dataSource.getConnection()) {
            // 获取所有表
            List<String> tables = getAllTables(conn);

            for (String table : tables) {
                sql.append("-- ----------------------------\n");
                sql.append("-- Table structure for `").append(table).append("`\n");
                sql.append("-- ----------------------------\n");

                // 获取表结构
                String createTableSQL = getCreateTableSQL(conn, table);
                sql.append("DROP TABLE IF EXISTS `").append(table).append("`;\n");
                sql.append(createTableSQL).append(";\n\n");

                // 获取表数据
                sql.append("-- ----------------------------\n");
                sql.append("-- Data for `").append(table).append("`\n");
                sql.append("-- ----------------------------\n");

                String insertSQL = getTableDataSQL(conn, table);
                if (!insertSQL.isEmpty()) {
                    sql.append(insertSQL).append("\n");
                }
            }

            // 获取视图
            List<String> views = getAllViews(conn);
            for (String view : views) {
                sql.append("-- ----------------------------\n");
                sql.append("-- View structure for `").append(view).append("`\n");
                sql.append("-- ----------------------------\n");
                String createViewSQL = getCreateViewSQL(conn, view);
                if (createViewSQL != null) {
                    sql.append(createViewSQL).append(";\n\n");
                }
            }
        }

        sql.append("\nSET FOREIGN_KEY_CHECKS = 1;\n");
        sql.append("-- 备份完成\n");

        Files.write(filePath, sql.toString().getBytes(StandardCharsets.UTF_8));
        log.info("JDBC备份完成: {}", filePath.toString());
    }

    /**
     * 获取所有表名
     */
    private List<String> getAllTables(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        String sql = "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE' ORDER BY TABLE_NAME";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        }
        return tables;
    }

    /**
     * 获取所有视图名
     */
    private List<String> getAllViews(Connection conn) throws SQLException {
        List<String> views = new ArrayList<>();
        String sql = "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'VIEW' ORDER BY TABLE_NAME";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                views.add(rs.getString("TABLE_NAME"));
            }
        }
        return views;
    }

    /**
     * 获取表的CREATE TABLE语句
     */
    private String getCreateTableSQL(Connection conn, String tableName) throws SQLException {
        String sql = "SHOW CREATE TABLE `" + tableName + "`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("Create Table");
            }
        }
        return "";
    }

    /**
     * 获取视图的CREATE VIEW语句
     */
    private String getCreateViewSQL(Connection conn, String viewName) throws SQLException {
        String sql = "SHOW CREATE VIEW `" + viewName + "`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("Create View");
            }
        }
        return null;
    }

    /**
     * 获取表的INSERT数据语句
     */
    private String getTableDataSQL(Connection conn, String tableName) throws SQLException {
        StringBuilder result = new StringBuilder();

        // 获取列名
        List<String> columns = new ArrayList<>();
        String columnQuery = "SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + tableName + "' ORDER BY ORDINAL_POSITION";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(columnQuery)) {
            while (rs.next()) {
                columns.add(rs.getString("COLUMN_NAME"));
            }
        }

        if (columns.isEmpty()) {
            return "";
        }

        // 获取数据
        String dataQuery = "SELECT * FROM `" + tableName + "`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(dataQuery)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                StringBuilder values = new StringBuilder();
                values.append("INSERT INTO `").append(tableName).append("` VALUES (");

                for (int i = 1; i <= columnCount; i++) {
                    if (i > 1) {
                        values.append(", ");
                    }

                    Object value = rs.getObject(i);
                    if (value == null) {
                        values.append("NULL");
                    } else if (value instanceof Number) {
                        values.append(value);
                    } else if (value instanceof byte[]) {
                        values.append("0x").append(bytesToHex((byte[]) value));
                    } else {
                        String strValue = value.toString();
                        // 转义特殊字符
                        strValue = strValue.replace("\\", "\\\\")
                                          .replace("'", "\\'")
                                          .replace("\n", "\\n")
                                          .replace("\r", "\\r")
                                          .replace("\t", "\\t");
                        values.append("'").append(strValue).append("'");
                    }
                }

                values.append(");\n");
                result.append(values);
            }
        }

        return result.toString();
    }

    /**
     * 字节数组转十六进制字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DatabaseBackupDTO> getBackups(Pageable pageable) {
        return backupRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toDTO);
    }

    @Override
    public InputStream getBackupFile(Long id, Long operatorId) {
        DatabaseBackup backup = backupRepository.findById(id)
                .orElseThrow(() -> new BusinessException("备份文件不存在"));

        try {
            return new FileInputStream(backup.getFilePath());
        } catch (FileNotFoundException e) {
            throw new BusinessException("备份文件不存在");
        }
    }

    @Override
    @Transactional
    public void deleteBackup(Long id) {
        DatabaseBackup backup = backupRepository.findById(id)
                .orElseThrow(() -> new BusinessException("备份文件不存在"));

        try {
            Files.deleteIfExists(Paths.get(backup.getFilePath()));
        } catch (IOException e) {
            log.warn("删除备份文件失败: {}", backup.getFilePath());
        }

        backupRepository.delete(backup);
    }

    private String extractDatabaseName(String url) {
        if (url == null || url.isEmpty()) {
            return "pet_adoption";
        }
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash == -1) {
            return "pet_adoption";
        }
        int start = lastSlash + 1;
        int end = url.indexOf('?', start);
        if (end == -1) {
            end = url.length();
        }
        return url.substring(start, end);
    }

    private DatabaseBackupDTO toDTO(DatabaseBackup backup) {
        DatabaseBackupDTO dto = new DatabaseBackupDTO();
        dto.setId(backup.getId());
        dto.setFileName(backup.getFileName());
        dto.setFilePath(backup.getFilePath());
        dto.setFileSize(backup.getFileSize());
        dto.setOperatorId(backup.getOperatorId());
        dto.setOperatorName(backup.getOperatorName());
        dto.setStatus(backup.getStatus());
        dto.setCreatedAt(backup.getCreatedAt());
        return dto;
    }
}