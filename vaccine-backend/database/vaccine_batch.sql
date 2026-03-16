-- 疫苗批次表：存储每种疫苗每个剂次的固定批次号
CREATE TABLE IF NOT EXISTS vaccine_batch (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    vaccine_id BIGINT NOT NULL COMMENT '疫苗ID',
    dose_number INT NOT NULL COMMENT '剂次',
    batch_number VARCHAR(50) NOT NULL COMMENT '批次号',
    manufacturer VARCHAR(100) DEFAULT NULL COMMENT '生产厂家',
    production_date DATE DEFAULT NULL COMMENT '生产日期',
    expiry_date DATE DEFAULT NULL COMMENT '有效期至',
    stock_quantity INT DEFAULT 0 COMMENT '库存数量',
    status TINYINT DEFAULT 1 COMMENT '状态 0-停用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_vaccine_dose (vaccine_id, dose_number) COMMENT '同一疫苗同一剂次唯一'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='疫苗批次表';

-- 插入示例数据（请根据实际情况修改批次号）
-- 1-乙肝疫苗（3针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(1, 1, 'HBV202401001', '深圳康泰生物'),
(1, 2, 'HBV202401002', '深圳康泰生物'),
(1, 3, 'HBV202401003', '深圳康泰生物');

-- 2-卡介苗（1针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(2, 1, 'BCG202401001', '上海生物制品研究所');

-- 3-脊灰疫苗（4针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(3, 1, 'IPV202401001', '北京科兴生物'),
(3, 2, 'IPV202401002', '北京科兴生物'),
(3, 3, 'IPV202401003', '北京科兴生物'),
(3, 4, 'IPV202401004', '北京科兴生物');

-- 4-百白破疫苗（4针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(4, 1, 'DPT202401001', '武汉生物制品研究所'),
(4, 2, 'DPT202401002', '武汉生物制品研究所'),
(4, 3, 'DPT202401003', '武汉生物制品研究所'),
(4, 4, 'DPT202401004', '武汉生物制品研究所');

-- 5-白破疫苗（1针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(5, 1, 'DT202401001', '武汉生物制品研究所');

-- 6-麻腮风疫苗（2针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(6, 1, 'MMR202401001', '北京天坛生物'),
(6, 2, 'MMR202401002', '北京天坛生物');

-- 7-乙脑减毒活疫苗（2针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(7, 1, 'JEV202401001', '成都生物制品研究所'),
(7, 2, 'JEV202401002', '成都生物制品研究所');

-- 8-A群流脑疫苗（2针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(8, 1, 'MenA202401001', '兰州生物制品研究所'),
(8, 2, 'MenA202401002', '兰州生物制品研究所');

-- 9-A+C群流脑疫苗（2针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(9, 1, 'MenAC202401001', '兰州生物制品研究所'),
(9, 2, 'MenAC202401002', '兰州生物制品研究所');

-- 10-甲肝减毒活疫苗（1针）
INSERT INTO vaccine_batch (vaccine_id, dose_number, batch_number, manufacturer) VALUES
(10, 1, 'HepA202401001', '长春生物制品研究所');

-- 查看插入的数据
-- SELECT vb.*, vi.vaccine_name
-- FROM vaccine_batch vb
-- LEFT JOIN vaccine_info vi ON vb.vaccine_id = vi.id
-- ORDER BY vb.vaccine_id, vb.dose_number;
