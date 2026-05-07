-- 宠物救助领养平台 - 宠物数据重置脚本
-- 执行方式: mysql -u root -p pet_adoption < data/reset_pets.sql

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- ============================================
-- 清空原有数据，包括
-- ============================================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE adoption_applications;
TRUNCATE TABLE pet_images;
TRUNCATE TABLE user_favorites;
TRUNCATE TABLE pets;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 宠物数据 (48只)
-- 选定品种：
-- 猫: Ragdoll(布偶猫), British_Shorthair(英短), Persian(波斯猫), Maine_Coon(缅因猫), Siamese(暹罗猫), Bengal(孟加拉猫)
-- 狗: Samoyed(萨摩耶), Beagle(比格), Pug(哈巴狗), Pomeranian(博美), Yorkshire_Terrier(约克夏), Chihuahua(吉娃娃)
-- ============================================

-- ============================================
-- 猫咪数据 (24只，每种品种4只)
-- ============================================

-- Ragdoll 布偶猫 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('雪球', 'CAT', 'Ragdoll/布偶猫', 1, 'MALE', 4.5, 'HEALTHY', 'AVAILABLE', 0, 1, '温顺粘人，喜欢被抱，蓝眼睛很漂亮', '救助站收留的流浪猫，性格稳定', '/api/images/pets/cats/ragdoll_1.jpg', 156, NOW(), NOW()),
('棉花糖', 'CAT', 'Ragdoll/布偶猫', 2, 'FEMALE', 5.0, 'HEALTHY', 'AVAILABLE', 1, 1, '安静优雅，喜欢撒娇，仙女猫', '原主人搬家无法带走，已做完绝育', '/api/images/pets/cats/ragdoll_2.jpg', 203, NOW(), NOW()),
('奶茶', 'CAT', 'Ragdoll/布偶猫', 1, 'MALE', 4.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼好动，喜欢玩耍，对人友善', '被遗弃在小区，已救助半年', '/api/images/pets/cats/ragdoll_3.jpg', 128, NOW(), NOW()),
('布丁', 'CAT', 'Ragdoll/布偶猫', 3, 'FEMALE', 5.5, 'HEALTHY', 'AVAILABLE', 1, 1, '温柔乖巧，喜欢被抚摸，不挑食', '救助站明星猫，等待有缘人', '/api/images/pets/cats/ragdoll_4.jpg', 189, NOW(), NOW());

-- British_Shorthair 英短 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('蓝宝', 'CAT', 'British_Shorthair/英短', 2, 'MALE', 5.0, 'HEALTHY', 'AVAILABLE', 1, 1, '圆脸可爱，性格温和，喜欢撒娇', '英短蓝猫，圆滚滚很可爱', '/api/images/pets/cats/british_1.jpg', 178, NOW(), NOW()),
('胖胖', 'CAT', 'British_Shorthair/英短', 1, 'FEMALE', 4.5, 'HEALTHY', 'AVAILABLE', 0, 1, '安静稳重，喜欢睡觉，适合上班族', '救助站收留，身体健康', '/api/images/pets/cats/british_2.jpg', 145, NOW(), NOW()),
('煤球', 'CAT', 'British_Shorthair/英短', 3, 'MALE', 6.0, 'HEALTHY', 'AVAILABLE', 1, 1, '独立性强，不粘人，适合新手', '原主人出国，已做完绝育', '/api/images/pets/cats/british_3.jpg', 167, NOW(), NOW()),
('小灰', 'CAT', 'British_Shorthair/英短', 2, 'FEMALE', 5.2, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺亲人，喜欢被抚摸，适合家庭', '流浪猫救助，性格稳定', '/api/images/pets/cats/british_4.jpg', 134, NOW(), NOW());

-- Persian 波斯猫 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('小白', 'CAT', 'Persian/波斯猫', 2, 'MALE', 4.8, 'HEALTHY', 'AVAILABLE', 1, 1, '优雅高贵，喜欢安静环境，长毛需要打理', '纯白色长毛猫，定期洗澡美容', '/api/images/pets/cats/persian_1.jpg', 198, NOW(), NOW()),
('公主', 'CAT', 'Persian/波斯猫', 1, 'FEMALE', 4.0, 'HEALTHY', 'AVAILABLE', 0, 1, '温柔乖巧，喜欢被抱，颜值担当', '救助站收留，等待领养', '/api/images/pets/cats/persian_2.jpg', 234, NOW(), NOW()),
('王子', 'CAT', 'Persian/波斯猫', 3, 'MALE', 5.5, 'HEALTHY', 'AVAILABLE', 1, 1, '安静内敛，需要耐心相处，适合有经验者', '原主人搬家无法带走', '/api/images/pets/cats/persian_3.jpg', 156, NOW(), NOW()),
('雪儿', 'CAT', 'Persian/波斯猫', 2, 'FEMALE', 4.5, 'HEALTHY', 'AVAILABLE', 1, 1, '优雅安静，喜欢晒太阳，不爱吵闹', '流浪猫救助，已做完绝育', '/api/images/pets/cats/persian_4.jpg', 189, NOW(), NOW());

-- Maine_Coon 缅因猫 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('大毛', 'CAT', 'Maine_Coon/缅因猫', 2, 'MALE', 8.0, 'HEALTHY', 'AVAILABLE', 1, 1, '体型大但性格温和，喜欢互动，适合大空间', '缅因猫，大型猫种，需要足够活动空间', '/api/images/pets/cats/maine_coon_1.jpg', 267, NOW(), NOW()),
('毛毛', 'CAT', 'Maine_Coon/缅因猫', 1, 'FEMALE', 6.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼好动，喜欢探险，好奇心强', '救助站收留，身体健康', '/api/images/pets/cats/maine_coon_2.jpg', 189, NOW(), NOW()),
('小巨', 'CAT', 'Maine_Coon/缅因猫', 3, 'MALE', 9.0, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺友善，喜欢被抚摸，适合家庭', '原主人出国，已做完绝育', '/api/images/pets/cats/maine_coon_3.jpg', 234, NOW(), NOW()),
('咪咪', 'CAT', 'Maine_Coon/缅因猫', 2, 'FEMALE', 7.5, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢睡觉，适合上班族', '流浪猫救助，性格稳定', '/api/images/pets/cats/maine_coon_4.jpg', 178, NOW(), NOW());

-- Siamese 暹罗猫 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('小黑', 'CAT', 'Siamese/暹罗猫', 1, 'MALE', 4.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼好动，喜欢互动，聪明机警', '暹罗猫，重点色，蓝眼睛', '/api/images/pets/cats/siamese_1.jpg', 198, NOW(), NOW()),
('黑妞', 'CAT', 'Siamese/暹罗猫', 2, 'FEMALE', 4.2, 'HEALTHY', 'AVAILABLE', 1, 1, '粘人爱叫，喜欢被关注，适合有时间的人', '救助站收留，已做完绝育', '/api/images/pets/cats/siamese_2.jpg', 167, NOW(), NOW()),
('巧克力', 'CAT', 'Siamese/暹罗猫', 1, 'MALE', 3.8, 'HEALTHY', 'AVAILABLE', 0, 1, '聪明活泼，喜欢玩耍，适合有耐心的人', '流浪猫救助，身体健康', '/api/images/pets/cats/siamese_3.jpg', 145, NOW(), NOW()),
('小暹', 'CAT', 'Siamese/暹罗猫', 3, 'FEMALE', 4.5, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺亲人，喜欢被抚摸，适合家庭', '原主人搬家无法带走', '/api/images/pets/cats/siamese_4.jpg', 189, NOW(), NOW());

-- Bengal 孟加拉猫 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('豹豹', 'CAT', 'Bengal/孟加拉猫', 2, 'MALE', 5.5, 'HEALTHY', 'AVAILABLE', 1, 1, '活泼好动，喜欢探险，野性美', '孟加拉豹猫，花纹漂亮', '/api/images/pets/cats/bengal_1.jpg', 234, NOW(), NOW()),
('小花', 'CAT', 'Bengal/孟加拉猫', 1, 'FEMALE', 4.5, 'HEALTHY', 'AVAILABLE', 0, 1, '聪明机警，喜欢互动，适合有经验者', '救助站收留，身体健康', '/api/images/pets/cats/bengal_2.jpg', 189, NOW(), NOW()),
('斑点', 'CAT', 'Bengal/孟加拉猫', 3, 'MALE', 6.0, 'HEALTHY', 'AVAILABLE', 1, 1, '独立性强，喜欢独处，适合上班族', '原主人出国，已做完绝育', '/api/images/pets/cats/bengal_3.jpg', 167, NOW(), NOW()),
('小豹', 'CAT', 'Bengal/孟加拉猫', 2, 'FEMALE', 5.0, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺亲人，喜欢被抚摸，适合家庭', '流浪猫救助，性格稳定', '/api/images/pets/cats/bengal_4.jpg', 198, NOW(), NOW());

-- ============================================
-- 狗狗数据 (24只，每种品种4只)
-- ============================================

-- Samoyed 萨摩耶 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('雪雪', 'DOG', 'Samoyed/萨摩耶', 2, 'FEMALE', 18.0, 'HEALTHY', 'AVAILABLE', 1, 1, '微笑天使，性格温和，喜欢雪', '萨摩耶白色，笑容治愈', '/api/images/pets/dogs/samoyed_1.jpg', 312, NOW(), NOW()),
('小白', 'DOG', 'Samoyed/萨摩耶', 1, 'MALE', 15.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼开朗，喜欢户外运动，适合有院子', '救助站收留，身体健康', '/api/images/pets/dogs/samoyed_2.jpg', 256, NOW(), NOW()),
('笑笑', 'DOG', 'Samoyed/萨摩耶', 3, 'FEMALE', 20.0, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺友善，喜欢被抚摸，适合家庭', '原主人出国，已做完绝育', '/api/images/pets/dogs/samoyed_3.jpg', 289, NOW(), NOW()),
('天使', 'DOG', 'Samoyed/萨摩耶', 2, 'MALE', 17.0, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢睡觉，适合上班族', '流浪狗救助，性格稳定', '/api/images/pets/dogs/samoyed_4.jpg', 234, NOW(), NOW());

-- Beagle 比格 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('小比', 'DOG', 'Beagle/比格', 2, 'MALE', 12.0, 'HEALTHY', 'AVAILABLE', 1, 1, '活泼好动，嗅觉灵敏，喜欢探险', '比格犬，适合有院子家庭', '/api/images/pets/dogs/beagle_1.jpg', 234, NOW(), NOW()),
('比比', 'DOG', 'Beagle/比格', 1, 'FEMALE', 10.0, 'HEALTHY', 'AVAILABLE', 0, 1, '温顺友善，喜欢互动，适合家庭', '救助站收留，身体健康', '/api/images/pets/dogs/beagle_2.jpg', 189, NOW(), NOW()),
('豆豆', 'DOG', 'Beagle/比格', 3, 'MALE', 13.0, 'HEALTHY', 'AVAILABLE', 1, 1, '聪明机警，喜欢玩耍，适合有耐心的人', '原主人出国，已做完绝育', '/api/images/pets/dogs/beagle_3.jpg', 167, NOW(), NOW()),
('小格', 'DOG', 'Beagle/比格', 2, 'FEMALE', 11.0, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢被抚摸，适合家庭', '流浪狗救助，性格稳定', '/api/images/pets/dogs/beagle_4.jpg', 198, NOW(), NOW());

-- Pug 哈巴狗 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('胖胖', 'DOG', 'Pug/哈巴狗', 2, 'MALE', 8.0, 'HEALTHY', 'AVAILABLE', 1, 1, '丑萌可爱，喜欢打呼噜，适合公寓', '哈巴狗，表情丰富', '/api/images/pets/dogs/pug_1.jpg', 267, NOW(), NOW()),
('小哈', 'DOG', 'Pug/哈巴狗', 1, 'FEMALE', 7.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼可爱，喜欢撒娇，怕热', '救助站收留，身体健康', '/api/images/pets/dogs/pug_2.jpg', 198, NOW(), NOW()),
('呼噜', 'DOG', 'Pug/哈巴狗', 3, 'MALE', 9.0, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢睡觉，适合上班族', '原主人出国，已做完绝育', '/api/images/pets/dogs/pug_3.jpg', 178, NOW(), NOW()),
('萌萌', 'DOG', 'Pug/哈巴狗', 2, 'FEMALE', 7.5, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺亲人，喜欢被抱，适合家庭', '流浪狗救助，性格稳定', '/api/images/pets/dogs/pug_4.jpg', 234, NOW(), NOW());

-- Pomeranian 博美 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('球球', 'DOG', 'Pomeranian/博美', 1, 'MALE', 3.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼可爱，喜欢玩耍，适合公寓', '博美犬，毛茸茸像小球', '/api/images/pets/dogs/pomeranian_1.jpg', 289, NOW(), NOW()),
('小美', 'DOG', 'Pomeranian/博美', 2, 'FEMALE', 3.5, 'HEALTHY', 'AVAILABLE', 1, 1, '聪明活泼，喜欢撒娇，不掉毛', '救助站收留，已做完绝育', '/api/images/pets/dogs/pomeranian_2.jpg', 234, NOW(), NOW()),
('毛球', 'DOG', 'Pomeranian/博美', 1, 'MALE', 2.8, 'HEALTHY', 'AVAILABLE', 0, 1, '温顺友善，喜欢互动，适合家庭', '流浪狗救助，身体健康', '/api/images/pets/dogs/pomeranian_3.jpg', 198, NOW(), NOW()),
('美美', 'DOG', 'Pomeranian/博美', 3, 'FEMALE', 4.0, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢被抚摸，适合上班族', '原主人出国，已做完绝育', '/api/images/pets/dogs/pomeranian_4.jpg', 167, NOW(), NOW());

-- Yorkshire_Terrier 约克夏 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('小约', 'DOG', 'Yorkshire_Terrier/约克夏', 2, 'FEMALE', 3.0, 'HEALTHY', 'AVAILABLE', 1, 1, '优雅可爱，喜欢被抱，适合公寓', '约克夏，长毛需要打理', '/api/images/pets/dogs/yorkshire_1.jpg', 234, NOW(), NOW()),
('约约', 'DOG', 'Yorkshire_Terrier/约克夏', 1, 'MALE', 2.5, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼好动，喜欢玩耍，适合有耐心的人', '救助站收留，身体健康', '/api/images/pets/dogs/yorkshire_2.jpg', 189, NOW(), NOW()),
('小夏', 'DOG', 'Yorkshire_Terrier/约克夏', 3, 'FEMALE', 3.2, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺亲人，喜欢互动，适合家庭', '原主人出国，已做完绝育', '/api/images/pets/dogs/yorkshire_3.jpg', 167, NOW(), NOW()),
('夏夏', 'DOG', 'Yorkshire_Terrier/约克夏', 2, 'MALE', 2.8, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢睡觉，适合上班族', '流浪狗救助，性格稳定', '/api/images/pets/dogs/yorkshire_4.jpg', 198, NOW(), NOW());

-- Chihuahua 吉娃娃 (4只)
INSERT INTO pets (name, species, breed, age, gender, weight, health_status, adoption_status, is_sterilized, is_vaccinated, personality, backstory, cover_image_url, view_count, created_at, updated_at) VALUES
('娃娃', 'DOG', 'Chihuahua/吉娃娃', 2, 'FEMALE', 2.5, 'HEALTHY', 'AVAILABLE', 1, 1, '小巧可爱，喜欢被抱，适合公寓', '吉娃娃，体型小好照顾', '/api/images/pets/dogs/chihuahua_1.jpg', 267, NOW(), NOW()),
('小吉', 'DOG', 'Chihuahua/吉娃娃', 1, 'MALE', 2.0, 'HEALTHY', 'AVAILABLE', 0, 1, '活泼好动，喜欢撒娇，适合有时间的人', '救助站收留，身体健康', '/api/images/pets/dogs/chihuahua_2.jpg', 198, NOW(), NOW()),
('吉吉', 'DOG', 'Chihuahua/吉娃娃', 3, 'FEMALE', 2.8, 'HEALTHY', 'AVAILABLE', 1, 1, '温顺亲人，喜欢互动，适合家庭', '原主人出国，已做完绝育', '/api/images/pets/dogs/chihuahua_3.jpg', 178, NOW(), NOW()),
('小娃娃', 'DOG', 'Chihuahua/吉娃娃', 2, 'MALE', 2.2, 'HEALTHY', 'AVAILABLE', 1, 1, '安静乖巧，喜欢睡觉，适合上班族', '流浪狗救助，性格稳定', '/api/images/pets/dogs/chihuahua_4.jpg', 234, NOW(), NOW());

-- ============================================
-- 完成
-- ============================================
SELECT '宠物数据导入完成' AS message;
SELECT COUNT(*) AS total_pets FROM pets;
SELECT species, COUNT(*) AS count FROM pets GROUP BY species;
