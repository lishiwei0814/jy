-- 创建数据库
CREATE DATABASE aquaculture CHARACTER SET utf8mb4;

USE aquaculture;

-- 用户表
CREATE TABLE sys_user (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          username VARCHAR(50) UNIQUE NOT NULL,
                          password VARCHAR(100) NOT NULL,
                          real_name VARCHAR(50),
                          phone VARCHAR(20),
                          role VARCHAR(20) DEFAULT 'worker',
                          pond_id BIGINT,
                          status TINYINT DEFAULT 1,
                          create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                          update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 塘口表
CREATE TABLE pond (
                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                      name VARCHAR(100) NOT NULL,
                      location VARCHAR(200),
                      area DECIMAL(10,2),
                      depth DECIMAL(10,2),
                      species VARCHAR(100),
                      stock_quantity INT,
                      stock_date DATE,
                      status TINYINT DEFAULT 1,
                      update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 水质监测表
CREATE TABLE water_quality (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               pond_id BIGINT NOT NULL,
                               dissolved_oxygen DECIMAL(10,2),
                               ph DECIMAL(10,2),
                               temperature DECIMAL(10,2),
                               ammonia_nitrogen DECIMAL(10,2),
                               nitrite DECIMAL(10,2),
                               turbidity DECIMAL(10,2),
                               status TINYINT DEFAULT 0,
                               create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                               INDEX idx_pond_time (pond_id, create_time)
);

-- 插入初始数据
INSERT INTO sys_user (username, password, real_name, role, status)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 'admin', 1);
-- 密码: 123456 (BCrypt加密后的值)


-- 预警规则表
CREATE TABLE alert_rule (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            pond_id BIGINT NOT NULL COMMENT '0表示全局规则',
                            indicator VARCHAR(50) NOT NULL COMMENT '指标: dissolvedOxygen, ph, temperature, ammoniaNitrogen, nitrite',
                            operator VARCHAR(20) NOT NULL COMMENT 'gt, lt, between',
                            min_value DECIMAL(10,2),
                            max_value DECIMAL(10,2),
                            level INT DEFAULT 1 COMMENT '1-提示 2-警告 3-严重',
                            message VARCHAR(500) NOT NULL COMMENT '预警消息模板',
                            enabled TINYINT DEFAULT 1,
                            update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 预警记录表
CREATE TABLE alert_record (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              pond_id BIGINT NOT NULL,
                              pond_name VARCHAR(100),
                              indicator VARCHAR(50),
                              actual_value DECIMAL(10,2),
                              threshold DECIMAL(10,2),
                              level INT DEFAULT 1,
                              message VARCHAR(500),
                              status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending, confirmed, resolved',
                              handler_id BIGINT,
                              handler_name VARCHAR(50),
                              remark VARCHAR(500),
                              create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                              update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              INDEX idx_pond_status (pond_id, status),
                              INDEX idx_create_time (create_time)
);

-- 设备表
CREATE TABLE device (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        pond_id BIGINT NOT NULL,
                        device_name VARCHAR(100) NOT NULL,
                        device_type VARCHAR(50) NOT NULL COMMENT 'aerator, feeder, pump, valve',
                        brand VARCHAR(100),
                        model VARCHAR(100),
                        ip_address VARCHAR(50),
                        port INT,
                        status VARCHAR(20) DEFAULT 'offline' COMMENT 'online, offline, running, stopped, fault',
                        is_enabled TINYINT DEFAULT 1,
                        last_online_time DATETIME,
                        update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        INDEX idx_pond_type (pond_id, device_type)
);

-- 设备操作日志表
CREATE TABLE device_log (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            device_id BIGINT NOT NULL,
                            device_name VARCHAR(100),
                            action VARCHAR(20) NOT NULL COMMENT 'start, stop, restart, adjust',
                            operator VARCHAR(50),
                            status VARCHAR(20),
                            remark VARCHAR(500),
                            create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                            INDEX idx_device_time (device_id, create_time)
);

-- 生产记录表
CREATE TABLE production_record (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   pond_id BIGINT NOT NULL,
                                   record_type VARCHAR(20) NOT NULL COMMENT 'feed, medicine, seed, harvest, daily',
                                   category VARCHAR(100),
                                   quantity DECIMAL(10,2),
                                   unit VARCHAR(20),
                                   cost DECIMAL(10,2),
                                   operator VARCHAR(50),
                                   remark VARCHAR(500),
                                   record_date DATE NOT NULL,
                                   create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                   INDEX idx_pond_type (pond_id, record_type),
                                   INDEX idx_date (record_date)
);

-- 每日日志表
CREATE TABLE daily_log (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           pond_id BIGINT NOT NULL,
                           log_date DATE NOT NULL,
                           weather VARCHAR(50),
                           temperature INT,
                           feed_status VARCHAR(200),
                           fish_status VARCHAR(200),
                           water_color VARCHAR(100),
                           equipment_status VARCHAR(200),
                           remark VARCHAR(500),
                           operator VARCHAR(50),
                           update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           UNIQUE KEY uk_pond_date (pond_id, log_date)
);

-- 插入默认预警规则
INSERT INTO alert_rule (pond_id, indicator, operator, min_value, max_value, level, message) VALUES
                                                                                                (0, 'dissolvedOxygen', 'lt', 4.0, NULL, 3, '溶解氧低于%.2fmg/L，有缺氧风险！当前值: %.2fmg/L'),
                                                                                                (0, 'dissolvedOxygen', 'lt', 5.0, NULL, 2, '溶解氧%.2fmg/L偏低，请注意观察'),
                                                                                                (0, 'ph', 'between', 6.5, 8.5, 2, 'pH值%.2f超出正常范围(6.5-8.5)'),
                                                                                                (0, 'temperature', 'gt', 30.0, NULL, 2, '水温%.2f℃过高，请注意降温'),
                                                                                                (0, 'temperature', 'lt', 10.0, NULL, 2, '水温%.2f℃过低，请注意保温'),
                                                                                                (0, 'ammoniaNitrogen', 'gt', 0.6, NULL, 3, '氨氮%.2fmg/L超标，有中毒风险！'),
                                                                                                (0, 'nitrite', 'gt', 0.15, NULL, 3, '亚硝酸盐%.2fmg/L超标！');