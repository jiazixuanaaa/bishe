-- ============================================
-- 疫苗ID重新编号脚本
-- 将疫苗ID从1开始连续编号
-- ============================================

-- 注意：执行前请先备份数据库！

SET FOREIGN_KEY_CHECKS = 0;

-- 创建临时映射表
DROP TABLE IF EXISTS temp_vaccine_id_map;
CREATE TEMPORARY TABLE temp_vaccine_id_map (
    old_id BIGINT,
    new_id BIGINT
);

-- 插入ID映射关系（旧ID -> 新ID）
INSERT INTO temp_vaccine_id_map (old_id, new_id) VALUES
(1, 1),   -- 卡介苗
(2, 2),   -- 乙肝疫苗
(3, 3),   -- 脊髓灰质炎疫苗
(5, 4),   -- 麻腮风疫苗
(7, 5),   -- A群流脑疫苗
(11, 6),  -- 百白破疫苗
(14, 7),  -- 麻风疫苗
(15, 8),  -- 乙脑减毒活疫苗
(19, 9),  -- 甲肝减毒活疫苗
(20, 10), -- 13价肺炎结合疫苗
(21, 11), -- 五联疫苗
(22, 12), -- b型流感嗜血杆菌疫苗
(23, 13), -- 轮状病毒疫苗（国产单价）
(24, 14), -- 轮状病毒疫苗（进口五价）
(25, 15), -- 23价肺炎多糖疫苗
(26, 16), -- 四联流脑疫苗
(27, 17), -- 手足口病疫苗
(28, 18), -- 四价流感疫苗
(29, 19), -- 水痘疫苗
(30, 20), -- 鼻喷流感减毒活疫苗
(31, 21); -- 狂犬病疫苗

-- 1. 更新接种记录表
UPDATE vaccination_record vr
INNER JOIN temp_vaccine_id_map m ON vr.vaccine_id = m.old_id
SET vr.vaccine_id = m.new_id;

-- 2. 更新预约记录表
UPDATE appointment_record ar
INNER JOIN temp_vaccine_id_map m ON ar.vaccine_id = m.old_id
SET ar.vaccine_id = m.new_id;

-- 3. 更新接种计划项表
UPDATE vaccination_plan_item vpi
INNER JOIN temp_vaccine_id_map m ON vpi.vaccine_id = m.old_id
SET vpi.vaccine_id = m.new_id;

-- 4. 更新疫苗计划规则表（注意实际表名是vaccination_plan_rule）
UPDATE vaccination_plan_rule vpr
INNER JOIN temp_vaccine_id_map m ON vpr.vaccine_id = m.old_id
SET vpr.vaccine_id = m.new_id;

-- 5. 更新疫苗信息表的ID（需要先用一个大的临时ID避免冲突）
-- 先全部加1000
UPDATE vaccine_info SET id = id + 1000 WHERE id IN (1,2,3,5,7,11,14,15,19,20,21,22,23,24,25,26,27,28,29,30,31);

-- 再根据映射更新为新ID
UPDATE vaccine_info vi
INNER JOIN temp_vaccine_id_map m ON vi.id = m.old_id + 1000
SET vi.id = m.new_id;

-- 6. 重置AUTO_INCREMENT
ALTER TABLE vaccine_info AUTO_INCREMENT = 22;

SET FOREIGN_KEY_CHECKS = 1;

-- 清理临时表
DROP TABLE IF EXISTS temp_vaccine_id_map;

-- 验证结果
SELECT id, vaccine_code, vaccine_name, dose_count FROM vaccine_info WHERE deleted = 0 ORDER BY id;


-- ============================================
-- 添加批次号字段并更新数据（使用新ID）
-- ============================================

-- 添加批次号字段
ALTER TABLE vaccine_info ADD COLUMN IF NOT EXISTS batch_numbers JSON DEFAULT NULL COMMENT '各剂次批次号，格式：{"1":"批次号1","2":"批次号2",...}';

-- 根据新ID更新批次号
-- id=1 卡介苗（1针）
UPDATE vaccine_info SET batch_numbers = '{"1":"BCG202401001"}' WHERE id = 1;

-- id=2 乙肝疫苗（3针）
UPDATE vaccine_info SET batch_numbers = '{"1":"HepB202401001","2":"HepB202401002","3":"HepB202401003"}' WHERE id = 2;

-- id=3 脊髓灰质炎疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"OPV202401001","2":"OPV202401002","3":"OPV202401003","4":"OPV202401004"}' WHERE id = 3;

-- id=4 麻腮风疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MMR202401001","2":"MMR202401002"}' WHERE id = 4;

-- id=5 A群流脑疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MenA202401001","2":"MenA202401002"}' WHERE id = 5;

-- id=6 百白破疫苗（5针）
UPDATE vaccine_info SET batch_numbers = '{"1":"DTaP202401001","2":"DTaP202401002","3":"DTaP202401003","4":"DTaP202401004","5":"DTaP202401005"}' WHERE id = 6;

-- id=7 麻风疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MR202401001","2":"MR202401002"}' WHERE id = 7;

-- id=8 乙脑减毒活疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"JELive202401001","2":"JELive202401002"}' WHERE id = 8;

-- id=9 甲肝减毒活疫苗（1针）
UPDATE vaccine_info SET batch_numbers = '{"1":"HepALive202401001"}' WHERE id = 9;

-- id=10 13价肺炎结合疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"PCV13202401001","2":"PCV13202401002","3":"PCV13202401003","4":"PCV13202401004"}' WHERE id = 10;

-- id=11 五联疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Pentaxim202401001","2":"Pentaxim202401002","3":"Pentaxim202401003","4":"Pentaxim202401004"}' WHERE id = 11;

-- id=12 b型流感嗜血杆菌疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Hib202401001","2":"Hib202401002","3":"Hib202401003","4":"Hib202401004"}' WHERE id = 12;

-- id=13 轮状病毒疫苗-国产单价（3针）
UPDATE vaccine_info SET batch_numbers = '{"1":"RV1202401001","2":"RV1202401002","3":"RV1202401003"}' WHERE id = 13;

-- id=14 轮状病毒疫苗-进口五价（3针）
UPDATE vaccine_info SET batch_numbers = '{"1":"RV5202401001","2":"RV5202401002","3":"RV5202401003"}' WHERE id = 14;

-- id=15 23价肺炎多糖疫苗（1针）
UPDATE vaccine_info SET batch_numbers = '{"1":"PPV23202401001"}' WHERE id = 15;

-- id=16 四联流脑疫苗（5针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MenACYW202401001","2":"MenACYW202401002","3":"MenACYW202401003","4":"MenACYW202401004","5":"MenACYW202401005"}' WHERE id = 16;

-- id=17 手足口病疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"EV71202401001","2":"EV71202401002"}' WHERE id = 17;

-- id=18 四价流感疫苗（1针/年）
UPDATE vaccine_info SET batch_numbers = '{"1":"IIV4202401001"}' WHERE id = 18;

-- id=19 水痘疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Varicella202401001","2":"Varicella202401002"}' WHERE id = 19;

-- id=20 鼻喷流感减毒活疫苗（1针/年）
UPDATE vaccine_info SET batch_numbers = '{"1":"LAIV202401001"}' WHERE id = 20;

-- id=21 狂犬病疫苗（5针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Rabies202401001","2":"Rabies202401002","3":"Rabies202401003","4":"Rabies202401004","5":"Rabies202401005"}' WHERE id = 21;

-- 最终验证
SELECT id, vaccine_code, vaccine_name, dose_count, batch_numbers FROM vaccine_info WHERE deleted = 0 ORDER BY id;
