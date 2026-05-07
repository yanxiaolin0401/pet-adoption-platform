-- pet-adoption-platform database schema
-- Updated: 2026-04-25
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS pet_adoption
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE pet_adoption;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS likes;
DROP TABLE IF EXISTS post_collections;
DROP TABLE IF EXISTS user_favorites;
DROP TABLE IF EXISTS pet_images;
DROP TABLE IF EXISTS adoption_applications;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS consultations;
DROP TABLE IF EXISTS complaints;
DROP TABLE IF EXISTS posts;
DROP TABLE IF EXISTS articles;
DROP TABLE IF EXISTS carousels;
DROP TABLE IF EXISTS pets;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ======================================
-- users
-- ======================================
CREATE TABLE users (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  email VARCHAR(100) UNIQUE,
  phone VARCHAR(20) UNIQUE,
  avatar_url VARCHAR(500),
  address VARCHAR(200),
  role ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
  status ENUM('ACTIVE','DISABLED') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_users_role(role),
  INDEX idx_users_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- pets
-- ======================================
CREATE TABLE pets (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  species ENUM('CAT','DOG','OTHER') NOT NULL,
  breed VARCHAR(100),
  age INT,
  gender ENUM('MALE','FEMALE') NOT NULL,
  weight DOUBLE,
  health_status ENUM('HEALTHY','RECOVERING','CHRONIC') DEFAULT 'HEALTHY',
  adoption_status ENUM('AVAILABLE','ADOPTED','PENDING') NOT NULL DEFAULT 'AVAILABLE',
  is_sterilized BOOLEAN DEFAULT FALSE,
  is_vaccinated BOOLEAN DEFAULT FALSE,
  personality TEXT,
  backstory TEXT,
  cover_image_url VARCHAR(500),
  view_count INT DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_pets_species(species),
  INDEX idx_pets_health(health_status),
  INDEX idx_pets_adoption(adoption_status),
  INDEX idx_pets_updated(updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- pet_images
-- ======================================
CREATE TABLE pet_images (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  pet_id BIGINT UNSIGNED NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pet_images_pet FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE,
  INDEX idx_pet_images_pet(pet_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- user_favorites
-- ======================================
CREATE TABLE user_favorites (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  pet_id BIGINT UNSIGNED NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_favorites_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_user_favorites_pet FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE,
  UNIQUE KEY uk_user_favorites_user_pet(user_id, pet_id),
  INDEX idx_user_favorites_user(user_id),
  INDEX idx_user_favorites_pet(pet_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- adoption_applications
-- ======================================
CREATE TABLE adoption_applications (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  application_no VARCHAR(50) NOT NULL UNIQUE,
  pet_id BIGINT UNSIGNED NOT NULL,
  applicant_id BIGINT UNSIGNED NOT NULL,
  application_reason TEXT NOT NULL,
  housing_type ENUM('OWNED','RENTED','OTHER') NOT NULL,
  housing_description TEXT,
  id_card_front_url VARCHAR(500) NOT NULL,
  id_card_back_url VARCHAR(500) NOT NULL,
  delivery_method ENUM('EXPRESS','SELF_PICKUP') NOT NULL DEFAULT 'SELF_PICKUP',
  delivery_address VARCHAR(500),
  application_status ENUM('PENDING','APPROVED','REJECTED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  review_notes TEXT,
  cancel_reason TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_adoption_pet FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE,
  CONSTRAINT fk_adoption_applicant FOREIGN KEY (applicant_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_adoption_pet_status(pet_id, application_status),
  INDEX idx_adoption_applicant(applicant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- articles
-- ======================================
CREATE TABLE articles (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  author_id BIGINT UNSIGNED NOT NULL,
  cover_image_url VARCHAR(500),
  summary TEXT,
  content LONGTEXT NOT NULL,
  article_type ENUM('NEWS','KNOWLEDGE','VOLUNTEER') NOT NULL DEFAULT 'NEWS',
  status ENUM('DRAFT','PUBLISHED') NOT NULL DEFAULT 'DRAFT',
  view_count INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_articles_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_articles_author(author_id),
  INDEX idx_articles_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- carousels 轮播图
-- ======================================
CREATE TABLE carousels (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  link_url VARCHAR(500),
  sort_order INT NOT NULL DEFAULT 0,
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_carousels_sort(sort_order),
  INDEX idx_carousels_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- posts
-- ======================================
CREATE TABLE posts (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  title VARCHAR(255) NOT NULL,
  summary TEXT,
  content LONGTEXT NOT NULL,
  forum_category ENUM('GENERAL','ADOPTION_EXPERIENCE','PET_CARE','VOLUNTEER') NOT NULL DEFAULT 'GENERAL',
  status ENUM('DRAFT','PUBLISHED','DELETED') NOT NULL DEFAULT 'DRAFT',
  view_count INT NOT NULL DEFAULT 0,
  like_count INT NOT NULL DEFAULT 0,
  comment_count INT NOT NULL DEFAULT 0,
  is_pinned BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_posts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_posts_user(user_id),
  INDEX idx_posts_status(status),
  INDEX idx_posts_created(created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- comments
-- ======================================
CREATE TABLE comments (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  parent_id BIGINT UNSIGNED NULL,
  content TEXT NOT NULL,
  like_count INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_comments_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
  CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES comments(id) ON DELETE CASCADE,
  INDEX idx_comments_post(post_id),
  INDEX idx_comments_user(user_id),
  INDEX idx_comments_parent(parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- likes
-- ======================================
CREATE TABLE likes (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  target_type ENUM('POST','COMMENT') NOT NULL,
  target_id BIGINT UNSIGNED NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_likes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  UNIQUE KEY uk_likes_user_target(user_id, target_type, target_id),
  INDEX idx_likes_target(target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- post_collections
-- ======================================
CREATE TABLE post_collections (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  post_id BIGINT UNSIGNED NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_post_collections_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_post_collections_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
  UNIQUE KEY uk_post_collections_user_post(user_id, post_id),
  INDEX idx_post_collections_user(user_id),
  INDEX idx_post_collections_post(post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- notifications
-- ======================================
CREATE TABLE notifications (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  notification_type ENUM('SYSTEM','ADOPTION_STATUS','COMMENT_REPLY','OTHER') NOT NULL DEFAULT 'SYSTEM',
  reference_id BIGINT UNSIGNED NULL,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_notifications_user_read(user_id, is_read),
  INDEX idx_notifications_type(notification_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- consultations
-- ======================================
CREATE TABLE consultations (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  consult_type ENUM('ADOPTION','PET_CARE','TECHNICAL','OTHER') NOT NULL DEFAULT 'ADOPTION',
  content TEXT NOT NULL,
  status ENUM('PENDING','REPLIED','CLOSED') NOT NULL DEFAULT 'PENDING',
  handler_id BIGINT UNSIGNED NULL,
  reply_content TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_consultations_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_consultations_handler FOREIGN KEY (handler_id) REFERENCES users(id) ON DELETE SET NULL,
  INDEX idx_consultations_user(user_id),
  INDEX idx_consultations_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- complaints
-- ======================================
CREATE TABLE complaints (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  complaint_type ENUM('ADOPTION_ISSUE','PET_ABUSE','SERVICE_COMPLAINT','OTHER') NOT NULL DEFAULT 'OTHER',
  content TEXT NOT NULL,
  status ENUM('PENDING','REPLIED','CLOSED') NOT NULL DEFAULT 'PENDING',
  handler_id BIGINT UNSIGNED NULL,
  reply_content TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_complaints_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_complaints_handler FOREIGN KEY (handler_id) REFERENCES users(id) ON DELETE SET NULL,
  INDEX idx_complaints_user(user_id),
  INDEX idx_complaints_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================================
-- seed data
-- ======================================
-- 插入默认用户账号
-- username: admin
-- password: 123456
INSERT INTO users (username, password_hash, nickname, email, role, status)
VALUES ('admin0', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Administrator0', 'admin@pet.com', 'USER', 'ACTIVE');

-- 插入默认管理员账号
-- username: manager1
-- password: 123456
INSERT INTO users (username, password_hash, nickname, email, role, status)
VALUES ('manager0', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Manager0', 'manager1@pet.com', 'ADMIN', 'ACTIVE');
