package com.pet.adoption.service.impl;

import com.pet.adoption.dto.request.LoginRequest;
import com.pet.adoption.dto.request.RegisterRequest;
import com.pet.adoption.dto.request.UserUpdateRequest;
import com.pet.adoption.dto.response.LoginResponse;
import com.pet.adoption.dto.response.PetListResponse;
import com.pet.adoption.dto.response.UserResponse;
import com.pet.adoption.dto.UserPreferenceDTO;
import com.pet.adoption.entity.Pet;
import com.pet.adoption.entity.PetImage;
import com.pet.adoption.entity.Post;
import com.pet.adoption.entity.User;
import com.pet.adoption.entity.UserFavorite;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.PetImageRepository;
import com.pet.adoption.repository.PetRepository;
import com.pet.adoption.repository.PostRepository;
import com.pet.adoption.repository.UserFavoriteRepository;
import com.pet.adoption.repository.UserRepository;
import com.pet.adoption.service.UserService;
import com.pet.adoption.util.JwtUtil;
import com.pet.adoption.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 *
 * @author sunhui
 * @since 1.0.0
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserFavoriteRepository userFavoriteRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private PetImageRepository petImageRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    // ==================== 认证相关 ====================

    @Override
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw BusinessException.badRequest("用户名已存在");
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw BusinessException.badRequest("邮箱已被注册");
        }

        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw BusinessException.badRequest("手机号已被注册");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw BusinessException.badRequest("两次密码不一致");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(PasswordUtil.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        // 支持管理员注册
        if (request.getRole() != null && "ADMIN".equals(request.getRole())) {
            user.setRole(User.Role.ADMIN);
        } else {
            user.setRole(User.Role.USER);
        }
        user.setStatus(User.UserStatus.ACTIVE);

        user = userRepository.save(user);
        return UserResponse.fromEntity(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> BusinessException.notFound("用户名或密码错误"));

        if (!PasswordUtil.matches(request.getPassword(), user.getPasswordHash())) {
            throw BusinessException.notFound("用户名或密码错误");
        }

        if (user.getStatus() == User.UserStatus.DISABLED) {
            throw BusinessException.forbidden("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole().name());

        return LoginResponse.create(
                token,
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getRole().name(),
                jwtExpiration
        );
    }

    @Override
    public UserResponse getUserInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        return UserResponse.fromEntity(user);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }

    // ==================== 个人中心 ====================

    @Override
    public UserResponse updateProfile(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }

        user = userRepository.save(user);
        return UserResponse.fromEntity(user);
    }

    @Override
    public void changePassword(Long userId, Object passwordRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));

        // 简化处理，实际需要解析passwordRequest
        // String oldPassword = ...
        // String newPassword = ...
        // 验证旧密码并更新
    }

    @Override
    public Page<?> getFavorites(Long userId, Pageable pageable) {
        List<UserFavorite> favorites = userFavoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<PetListResponse> petResponses = favorites.stream()
                .map(fav -> {
                    Pet pet = fav.getPet();
                    PetImage coverImage = petImageRepository.findCoverByPetId(pet.getId());
                    return PetListResponse.fromEntity(pet, coverImage, true);
                })
                .collect(Collectors.toList());

        return new PageImpl<>(petResponses, pageable, petResponses.size());
    }

    @Override
    public Page<?> getMyPosts(Long userId, Pageable pageable) {
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Override
    public UserPreferenceDTO getPreference(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));

        UserPreferenceDTO dto = new UserPreferenceDTO();
        dto.setPreferredSpecies(user.getPreferredSpecies());
        dto.setPreferredBreed(user.getPreferredBreed());
        dto.setPreferredMinAge(user.getPreferredMinAge());
        dto.setPreferredMaxAge(user.getPreferredMaxAge());
        dto.setPreferredGender(user.getPreferredGender());
        return dto;
    }

    @Override
    public void updatePreference(Long userId, UserPreferenceDTO preferenceDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));

        user.setPreferredSpecies(preferenceDTO.getPreferredSpecies());
        user.setPreferredBreed(preferenceDTO.getPreferredBreed());
        user.setPreferredMinAge(preferenceDTO.getPreferredMinAge());
        user.setPreferredMaxAge(preferenceDTO.getPreferredMaxAge());
        user.setPreferredGender(preferenceDTO.getPreferredGender());

        userRepository.save(user);
    }

    // ==================== 管理员功能 ====================

    @Override
    public Page<UserResponse> getUserList(String role, String status, String keyword, Pageable pageable) {
        Page<User> users;
        String normalizedRole = role == null ? null : role.trim();
        String normalizedStatus = status == null ? null : status.trim();

        if (normalizedRole != null && normalizedRole.isEmpty()) {
            normalizedRole = null;
        }
        if (normalizedStatus != null && normalizedStatus.isEmpty()) {
            normalizedStatus = null;
        }
        if (normalizedRole != null) {
            normalizedRole = normalizedRole.toUpperCase();
        }
        if (normalizedStatus != null) {
            normalizedStatus = normalizedStatus.toUpperCase();
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            users = userRepository.search(keyword, pageable);
        } else if (normalizedRole != null && normalizedStatus != null) {
            User.Role userRole = User.Role.valueOf(normalizedRole);
            User.UserStatus userStatus = User.UserStatus.valueOf(normalizedStatus);
            users = userRepository.findByRoleAndStatus(userRole, userStatus, pageable);
        } else if (normalizedRole != null) {
            User.Role userRole = User.Role.valueOf(normalizedRole);
            users = userRepository.findByRole(userRole, pageable);
        } else if (normalizedStatus != null) {
            User.UserStatus userStatus = User.UserStatus.valueOf(normalizedStatus);
            users = userRepository.findByStatus(userStatus, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }

        return users.map(UserResponse::fromEntity);
    }

    @Override
    public void updateUserStatus(Long userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        user.setStatus(User.UserStatus.valueOf(status));
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));

        if (user.getRole() == User.Role.ADMIN) {
            throw BusinessException.forbidden("不能删除管理员账号");
        }

        userRepository.delete(user);
    }

    @Override
    public void resetPassword(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));

        // 重置为默认密码
        user.setPasswordHash(PasswordUtil.encode("123456"));
        userRepository.save(user);
    }
}
