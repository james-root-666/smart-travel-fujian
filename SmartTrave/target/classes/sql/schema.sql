-- 创建数据库
CREATE DATABASE IF NOT EXISTS smarttravel CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smarttravel;

-- 用户表
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 景区表
DROP TABLE IF EXISTS attractions;
CREATE TABLE attractions (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    location VARCHAR(200) NOT NULL,
    description TEXT,
    image VARCHAR(500),
    details TEXT,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    INDEX idx_name (name),
    FULLTEXT idx_description (description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 行程规划表
DROP TABLE IF EXISTS trip_plans;
CREATE TABLE trip_plans (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    destination VARCHAR(200) NOT NULL,
    start_date DATE NOT NULL,
    days INT NOT NULL,
    preferences JSON,
    plan_details TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 聊天消息表
DROP TABLE IF EXISTS chat_messages;
CREATE TABLE chat_messages (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    message TEXT NOT NULL,
    response TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入示例景区数据
INSERT INTO attractions (name, location, description, image, details, latitude, longitude) VALUES
('鼓浪屿', '厦门市思明区', '鼓浪屿是厦门的一个小岛，以其独特的建筑风格和美丽的海景而闻名。岛上有很多历史建筑和博物馆，是一个理想的旅游目的地。', 'https://images.unsplash.com/photo-1547036967-23d11aacaee0?w=800', '鼓浪屿位于厦门岛西南隅，面积约1.87平方公里，与厦门岛隔海相望。岛上气候宜人，四季如春，无车马喧嚣，有鸟语花香，素有"海上花园"之誉。', 24.4471, 118.0669),
('三坊七巷', '福州市鼓楼区', '三坊七巷是福州的历史文化街区，保存了大量明清时期的古建筑，是了解福州历史文化的重要场所。', 'https://images.unsplash.com/photo-1515542622106-78bda8ba0e5b?w=800', '三坊七巷起于晋，完善于唐五代，至明清鼎盛，古老的坊巷格局至今基本保留完整，是中国都市仅存的一块"里坊制度活化石"。', 26.0745, 119.2965),
('武夷山', '南平市武夷山市', '武夷山是世界自然与文化双重遗产，以其独特的丹霞地貌和丰富的生物多样性而闻名。', 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800', '武夷山位于福建省西北部，是中国著名的风景旅游区和避暑胜地。属典型的丹霞地貌，是首批国家级重点风景名胜区之一。', 27.7566, 117.6384),
('土楼', '龙岩市永定区', '福建土楼是客家文化的象征，以其独特的圆形和方形建筑结构而闻名于世，被列入世界文化遗产。', 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800', '福建土楼产生于宋元，成熟于明末、清代和民国时期。土楼以生土为主要建筑材料、生土与木结构相结合，并不同程度地使用石材的大型居民建筑。', 24.7236, 116.7326),
('湄洲岛', '莆田市秀屿区', '湄洲岛是妈祖文化的发源地，岛上建有妈祖祖庙，是海内外妈祖信众的朝圣中心。', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800', '湄洲岛位于福建省莆田市中心东南42公里，是莆田市第二大岛，全岛南北纵向狭长，形如娥眉，故称湄洲。', 25.0789, 119.1234);

-- 网站统计表
DROP TABLE IF EXISTS site_statistics;
CREATE TABLE site_statistics (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    stat_key VARCHAR(50) NOT NULL UNIQUE COMMENT '统计项标识',
    stat_value BIGINT NOT NULL DEFAULT 0 COMMENT '统计值',
    description VARCHAR(200) COMMENT '描述',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入初始统计数据
INSERT INTO site_statistics (stat_key, stat_value, description) VALUES
('hot_spots', 71, '热门景点数量'),
('active_users', 100, '活跃用户数量'),
('trip_plans', 0, '行程规划次数'),
('ai_consultations', 0, 'AI咨询次数');
