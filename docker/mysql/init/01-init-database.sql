-- GoodLog 프로젝트 초기 데이터베이스 설정
-- Author: goodlog-project team
-- Description: Initial database setup for DiveLog platform

-- 데이터베이스 생성 확인
CREATE DATABASE IF NOT EXISTS goodlog_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 사용자 생성 및 권한 부여
CREATE USER IF NOT EXISTS 'goodlog_user'@'%' IDENTIFIED BY 'goodlog123!';
GRANT ALL PRIVILEGES ON goodlog_db.* TO 'goodlog_user'@'%';
FLUSH PRIVILEGES;

-- 데이터베이스 선택
USE goodlog_db;

-- 시간대 설정
SET time_zone = '+09:00';

-- 기본 테이블 생성 (사용자)
CREATE TABLE IF NOT EXISTS users (
    idx INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(255),
    provider ENUM('LOCAL', 'GOOGLE', 'KAKAO') DEFAULT 'LOCAL',
    provider_id VARCHAR(255),
    profile_image_url TEXT,
    enabled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_provider (provider),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 이메일 인증 테이블
CREATE TABLE IF NOT EXISTS email_verify (
    idx INT AUTO_INCREMENT PRIMARY KEY,
    user_idx INT NOT NULL,
    uuid VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP DEFAULT (CURRENT_TIMESTAMP + INTERVAL 24 HOUR),
    
    FOREIGN KEY (user_idx) REFERENCES users(idx) ON DELETE CASCADE,
    INDEX idx_uuid (uuid),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 다이빙 로그 테이블 (기본 구조)
CREATE TABLE IF NOT EXISTS dive_logs (
    idx INT AUTO_INCREMENT PRIMARY KEY,
    user_idx INT NOT NULL,
    log_number INT NOT NULL,
    dive_date DATE NOT NULL,
    site_name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    max_depth DECIMAL(5, 2),
    avg_depth DECIMAL(5, 2),
    dive_time INT, -- 분 단위
    water_temp DECIMAL(4, 1),
    visibility DECIMAL(4, 1),
    weight_used DECIMAL(4, 1),
    entry_time TIME,
    exit_time TIME,
    buddy_name VARCHAR(255),
    notes TEXT,
    weather VARCHAR(100),
    surface_interval INT, -- 분 단위
    tank_start_pressure INT,
    tank_end_pressure INT,
    is_public BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_idx) REFERENCES users(idx) ON DELETE CASCADE,
    INDEX idx_user_log (user_idx, log_number),
    INDEX idx_dive_date (dive_date),
    INDEX idx_location (latitude, longitude),
    INDEX idx_public (is_public),
    
    UNIQUE KEY unique_user_log (user_idx, log_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 로그 이미지 테이블
CREATE TABLE IF NOT EXISTS dive_log_images (
    idx INT AUTO_INCREMENT PRIMARY KEY,
    dive_log_idx INT NOT NULL,
    image_url TEXT NOT NULL,
    image_order INT DEFAULT 0,
    caption TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (dive_log_idx) REFERENCES dive_logs(idx) ON DELETE CASCADE,
    INDEX idx_dive_log (dive_log_idx),
    INDEX idx_order (dive_log_idx, image_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 해양생물 관찰 기록 테이블
CREATE TABLE IF NOT EXISTS marine_life_sightings (
    idx INT AUTO_INCREMENT PRIMARY KEY,
    dive_log_idx INT NOT NULL,
    species_name VARCHAR(255) NOT NULL,
    quantity INT DEFAULT 1,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (dive_log_idx) REFERENCES dive_logs(idx) ON DELETE CASCADE,
    INDEX idx_dive_log (dive_log_idx),
    INDEX idx_species (species_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 관리자 계정 생성 (개발용)
INSERT IGNORE INTO users (email, name, password, enabled, provider) 
VALUES ('admin@goodlog.com', 'GoodLog Admin', '$2a$10$8K7Q9Y4pYHsF9Y4pYHsF9O', TRUE, 'LOCAL');

-- 성공 메시지
SELECT 'GoodLog Database initialized successfully!' as message;