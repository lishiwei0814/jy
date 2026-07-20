-- ============================================================
-- 水产养殖管理系统 - 数据库建表脚本
-- 数据库: aquaculture
-- 字符集: utf8mb4
-- 对应实体: com.aquaculture.entity.*
-- 共 11 张表: sys_user / pond / water_quality / alert_rule /
--           alert_record / device / device_log / production_record /
--           daily_log / trace_batch / trace_record
-- ============================================================

-- 创建数据库
-- CREATE DATABASE IF NOT EXISTS aquaculture
--     CHARACTER SET utf8mb4
--     COLLATE utf8mb4_unicode_ci;
--
-- USE aquaculture;

-- ============================================================
-- 1. 用户表 sys_user  (对应 User.java)
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username    VARCHAR(50)  UNIQUE NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name   VARCHAR(50)  COMMENT '真实姓名',
    phone       VARCHAR(20)  COMMENT '手机号',
    role        VARCHAR(20)  DEFAULT 'worker' COMMENT '角色: admin/manager/worker',
    pond_id     BIGINT       COMMENT '负责的塘口ID',
    status      TINYINT      DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role     (role),
    INDEX idx_pond     (pond_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 塘口表 pond  (对应 Pond.java)
-- ============================================================
DROP TABLE IF EXISTS pond;
CREATE TABLE pond (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name           VARCHAR(100)  NOT NULL COMMENT '塘口名称',
    location       VARCHAR(200)  COMMENT '位置',
    area           DECIMAL(10,2) COMMENT '面积(亩)',
    depth          DECIMAL(10,2) COMMENT '深度(米)',
    species        VARCHAR(100)  COMMENT '养殖品种',
    stock_quantity INT           COMMENT '投放数量',
    stock_date     DATETIME      COMMENT '投放日期(对应实体LocalDateTime)',
    status         TINYINT       DEFAULT 1 COMMENT '状态: 0-停用 1-正常',
    create_time    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='塘口表';

-- ============================================================
-- 3. 水质监测表 water_quality  (对应 WaterQuality.java)
-- ============================================================
DROP TABLE IF EXISTS water_quality;
CREATE TABLE water_quality (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    pond_id           BIGINT       NOT NULL COMMENT '塘口ID',
    dissolved_oxygen  DECIMAL(10,2) COMMENT '溶解氧(mg/L)',
    ph                DECIMAL(10,2) COMMENT 'pH值',
    temperature       DECIMAL(10,2) COMMENT '水温(℃)',
    ammonia_nitrogen  DECIMAL(10,2) COMMENT '氨氮(mg/L)',
    nitrite           DECIMAL(10,2) COMMENT '亚硝酸盐(mg/L)',
    turbidity         DECIMAL(10,2) COMMENT '浊度(NTU)',
    status            TINYINT      DEFAULT 0 COMMENT '状态: 0-正常 1-预警 2-超标',
    create_time       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_pond_time (pond_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水质监测表';

-- ============================================================
-- 4. 预警规则表 alert_rule  (对应 AlertRule.java)
-- ============================================================
DROP TABLE IF EXISTS alert_rule;
CREATE TABLE alert_rule (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    pond_id    BIGINT       NOT NULL DEFAULT 0 COMMENT '塘口ID, 0表示全局规则',
    indicator  VARCHAR(50)  NOT NULL COMMENT '指标: dissolvedOxygen/ph/temperature/ammoniaNitrogen/nitrite',
    operator   VARCHAR(20)  NOT NULL COMMENT '操作符: gt(大于)/lt(小于)/between(区间)',
    min_value  DECIMAL(10,2) COMMENT '最小值',
    max_value  DECIMAL(10,2) COMMENT '最大值',
    level      INT          DEFAULT 1 COMMENT '预警级别: 1-提示 2-警告 3-严重',
    message    VARCHAR(500) NOT NULL COMMENT '预警消息模板',
    enabled    TINYINT      DEFAULT 1 COMMENT '是否启用: 0-禁用 1-启用',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_pond_enabled (pond_id, enabled),
    INDEX idx_indicator    (indicator)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警规则表';

-- ============================================================
-- 5. 预警记录表 alert_record  (对应 AlertRecord.java)
-- ============================================================
DROP TABLE IF EXISTS alert_record;
CREATE TABLE alert_record (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    pond_id       BIGINT       NOT NULL COMMENT '塘口ID',
    pond_name     VARCHAR(100) COMMENT '塘口名称(冗余)',
    indicator     VARCHAR(50)  COMMENT '指标名称',
    actual_value  DECIMAL(10,2) COMMENT '实际值',
    threshold     DECIMAL(10,2) COMMENT '阈值',
    level         INT          DEFAULT 1 COMMENT '预警级别: 1-提示 2-警告 3-严重',
    message       VARCHAR(500) COMMENT '预警消息',
    status        VARCHAR(20)  DEFAULT 'pending' COMMENT '状态: pending-待处理 confirmed-已确认 resolved-已解决',
    handler_id    BIGINT       COMMENT '处理人ID',
    handler_name  VARCHAR(50)  COMMENT '处理人姓名',
    remark        VARCHAR(500) COMMENT '处理备注',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_pond_status (pond_id, status),
    INDEX idx_status      (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警记录表';

-- ============================================================
-- 6. 设备表 device  (对应 Device.java)
-- ============================================================
DROP TABLE IF EXISTS device;
CREATE TABLE device (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    pond_id         BIGINT       NOT NULL COMMENT '塘口ID',
    device_name     VARCHAR(100) NOT NULL COMMENT '设备名称',
    device_type     VARCHAR(50)  NOT NULL COMMENT '设备类型: aerator-增氧机/feeder-投料机/pump-水泵/valve-阀门',
    brand           VARCHAR(100) COMMENT '品牌',
    model           VARCHAR(100) COMMENT '型号',
    ip_address      VARCHAR(50)  COMMENT 'IP地址',
    port            INT          COMMENT '端口',
    status          VARCHAR(20)  DEFAULT 'offline' COMMENT '状态: online/offline/running/stopped/fault',
    is_enabled      TINYINT      DEFAULT 1 COMMENT '是否启用: 0-禁用 1-启用',
    last_online_time DATETIME    COMMENT '最后在线时间',
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_pond_type (pond_id, device_type),
    INDEX idx_status    (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- ============================================================
-- 7. 设备操作日志表 device_log  (对应 DeviceLog.java)
-- ============================================================
DROP TABLE IF EXISTS device_log;
CREATE TABLE device_log (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    device_id   BIGINT       NOT NULL COMMENT '设备ID',
    device_name VARCHAR(100) COMMENT '设备名称(冗余)',
    action      VARCHAR(20)  NOT NULL COMMENT '操作: start-启动/stop-停止/restart-重启/adjust-调节',
    operator    VARCHAR(50)  COMMENT '操作人',
    status      VARCHAR(20)  COMMENT '操作结果状态',
    remark      VARCHAR(500) COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_device_time (device_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备操作日志表';

-- ============================================================
-- 8. 生产记录表 production_record  (对应 ProductionRecord.java)
-- ============================================================
DROP TABLE IF EXISTS production_record;
CREATE TABLE production_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    pond_id     BIGINT       NOT NULL COMMENT '塘口ID',
    record_type VARCHAR(20)  NOT NULL COMMENT '记录类型: feed-饲料/medicine-药品/seed-苗种/harvest-收获/daily-日常',
    category    VARCHAR(100) COMMENT '具体分类(饲料品牌、药品名称等)',
    quantity    DECIMAL(10,2) COMMENT '数量',
    unit        VARCHAR(20)  COMMENT '单位',
    cost        DECIMAL(10,2) COMMENT '成本(元)',
    operator    VARCHAR(50)  COMMENT '操作人',
    remark      VARCHAR(500) COMMENT '备注',
    record_date DATE         NOT NULL COMMENT '记录日期',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_pond_type (pond_id, record_type),
    INDEX idx_date      (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产记录表';

-- ============================================================
-- 9. 每日日志表 daily_log  (对应 DailyLog.java)
-- ============================================================
DROP TABLE IF EXISTS daily_log;
CREATE TABLE daily_log (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    pond_id          BIGINT       NOT NULL COMMENT '塘口ID',
    log_date         DATE         NOT NULL COMMENT '日志日期',
    weather          VARCHAR(50)  COMMENT '天气状况',
    temperature      INT          COMMENT '气温(℃)',
    feed_status      VARCHAR(200) COMMENT '投喂情况',
    fish_status      VARCHAR(200) COMMENT '鱼群活动情况',
    water_color      VARCHAR(100) COMMENT '水色',
    equipment_status VARCHAR(200) COMMENT '设备运行情况',
    remark           VARCHAR(500) COMMENT '备注',
    operator         VARCHAR(50)  COMMENT '操作人',
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_pond_date (pond_id, log_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日日志表';

-- ============================================================
-- 10. 追溯批次表 trace_batch  (对应 TraceBatch.java) [新增]
-- ============================================================
DROP TABLE IF EXISTS trace_batch;
CREATE TABLE trace_batch (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    batch_code       VARCHAR(64)  UNIQUE NOT NULL COMMENT '追溯码',
    pond_id          BIGINT       NOT NULL COMMENT '塘口ID',
    pond_name        VARCHAR(100) COMMENT '塘口名称(冗余)',
    species          VARCHAR(100) COMMENT '品种',
    initial_quantity INT          COMMENT '初始数量',
    current_quantity INT          COMMENT '当前数量',
    stock_date       DATE         COMMENT '投放日期',
    harvest_date     DATE         COMMENT '预计收获日期',
    status           VARCHAR(20)  DEFAULT 'growing' COMMENT '状态: growing-养殖中/harvested-已收获/sold-已销售',
    quality_grade    VARCHAR(20)  COMMENT '品质等级',
    certificate      VARCHAR(500) COMMENT '认证信息',
    qr_code          VARCHAR(500) COMMENT '二维码图片路径',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_batch_code  (batch_code),
    INDEX idx_pond_status (pond_id, status),
    INDEX idx_status      (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='追溯批次表';

-- ============================================================
-- 11. 追溯记录表 trace_record  (对应 TraceRecord.java) [新增]
-- ============================================================
DROP TABLE IF EXISTS trace_record;
CREATE TABLE trace_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    batch_code  VARCHAR(64)  NOT NULL COMMENT '追溯码',
    stage       VARCHAR(50)  NOT NULL COMMENT '阶段: stock-投放/feeding-投喂/medicine-用药/water-水质/harvest-收获/transport-运输/sale-销售',
    stage_name  VARCHAR(100) COMMENT '阶段名称',
    content     TEXT         COMMENT '记录内容',
    operator    VARCHAR(50)  COMMENT '操作人',
    attachment  VARCHAR(500) COMMENT '附件图片路径',
    record_time DATETIME     COMMENT '记录时间',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_batch_code  (batch_code),
    INDEX idx_stage       (stage),
    INDEX idx_record_time (record_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='追溯记录表';

-- ============================================================
-- 初始数据
-- ============================================================

-- 默认管理员账号 (密码: 123456, BCrypt 加密)
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 'admin', 1);

-- 默认预警规则(pond_id=0 表示全局规则)
INSERT INTO alert_rule (pond_id, indicator, operator, min_value, max_value, level, message) VALUES
(0, 'dissolvedOxygen', 'lt', 4.0, NULL, 3, '溶解氧低于%.2fmg/L，有缺氧风险！当前值: %.2fmg/L'),
(0, 'dissolvedOxygen', 'lt', 5.0, NULL, 2, '溶解氧%.2fmg/L偏低，请注意观察'),
(0, 'ph', 'between', 6.5, 8.5, 2, 'pH值%.2f超出正常范围(6.5-8.5)'),
(0, 'temperature', 'gt', 30.0, NULL, 2, '水温%.2f℃过高，请注意降温'),
(0, 'temperature', 'lt', 10.0, NULL, 2, '水温%.2f℃过低，请注意保温'),
(0, 'ammoniaNitrogen', 'gt', 0.6, NULL, 3, '氨氮%.2fmg/L超标，有中毒风险！'),
(0, 'nitrite', 'gt', 0.15, NULL, 3, '亚硝酸盐%.2fmg/L超标！');
