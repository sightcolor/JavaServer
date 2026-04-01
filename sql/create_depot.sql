CREATE TABLE `depot` (
  `id` BIGINT PRIMARY KEY COMMENT '固定为1',
  `name` VARCHAR(100) NOT NULL COMMENT '配送中心名称',
  `address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `lng` DECIMAL(10, 6) NOT NULL COMMENT '仓库经度',
  `lat` DECIMAL(10, 6) NOT NULL COMMENT '仓库纬度',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送中心/起点位置配置表';

-- 初始化默认起点 (例如演示坐标)
INSERT INTO `depot` (`id`, `name`, `address`, `lng`, `lat`) 
VALUES (1, '社区团购总仓', '演示中心路1号', 116.3800, 39.9000);
