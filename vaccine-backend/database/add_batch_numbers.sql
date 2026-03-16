-- 在疫苗表中添加各剂次批次号字段（JSON格式）
ALTER TABLE vaccine_info ADD COLUMN batch_numbers JSON DEFAULT NULL COMMENT '各剂次批次号，格式：{"1":"批次号1","2":"批次号2",...}';

-- 根据实际疫苗ID和剂次数更新批次号（请根据实际情况修改批次号值）

-- id=1 卡介苗（1针）
UPDATE vaccine_info SET batch_numbers = '{"1":"BCG202401001"}' WHERE id = 1;

-- id=2 乙肝疫苗（3针）
UPDATE vaccine_info SET batch_numbers = '{"1":"HepB202401001","2":"HepB202401002","3":"HepB202401003"}' WHERE id = 2;

-- id=3 脊髓灰质炎疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"OPV202401001","2":"OPV202401002","3":"OPV202401003","4":"OPV202401004"}' WHERE id = 3;

-- id=5 麻腮风疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MMR202401001","2":"MMR202401002"}' WHERE id = 5;

-- id=7 A群流脑疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MenA202401001","2":"MenA202401002"}' WHERE id = 7;

-- id=11 百白破疫苗（5针）
UPDATE vaccine_info SET batch_numbers = '{"1":"DTaP202401001","2":"DTaP202401002","3":"DTaP202401003","4":"DTaP202401004","5":"DTaP202401005"}' WHERE id = 11;

-- id=14 麻风疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MR202401001","2":"MR202401002"}' WHERE id = 14;

-- id=15 乙脑减毒活疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"JELive202401001","2":"JELive202401002"}' WHERE id = 15;

-- id=19 甲肝减毒活疫苗（1针）
UPDATE vaccine_info SET batch_numbers = '{"1":"HepALive202401001"}' WHERE id = 19;

-- id=20 13价肺炎结合疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"PCV13202401001","2":"PCV13202401002","3":"PCV13202401003","4":"PCV13202401004"}' WHERE id = 20;

-- id=21 五联疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Pentaxim202401001","2":"Pentaxim202401002","3":"Pentaxim202401003","4":"Pentaxim202401004"}' WHERE id = 21;

-- id=22 b型流感嗜血杆菌疫苗（4针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Hib202401001","2":"Hib202401002","3":"Hib202401003","4":"Hib202401004"}' WHERE id = 22;

-- id=23 轮状病毒疫苗-国产单价（3针）
UPDATE vaccine_info SET batch_numbers = '{"1":"RV1202401001","2":"RV1202401002","3":"RV1202401003"}' WHERE id = 23;

-- id=24 轮状病毒疫苗-进口五价（3针）
UPDATE vaccine_info SET batch_numbers = '{"1":"RV5202401001","2":"RV5202401002","3":"RV5202401003"}' WHERE id = 24;

-- id=25 23价肺炎多糖疫苗（1针）
UPDATE vaccine_info SET batch_numbers = '{"1":"PPV23202401001"}' WHERE id = 25;

-- id=26 四联流脑疫苗（5针）
UPDATE vaccine_info SET batch_numbers = '{"1":"MenACYW202401001","2":"MenACYW202401002","3":"MenACYW202401003","4":"MenACYW202401004","5":"MenACYW202401005"}' WHERE id = 26;

-- id=27 手足口病疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"EV71202401001","2":"EV71202401002"}' WHERE id = 27;

-- id=28 四价流感疫苗（1针/年）
UPDATE vaccine_info SET batch_numbers = '{"1":"IIV4202401001"}' WHERE id = 28;

-- id=29 水痘疫苗（2针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Varicella202401001","2":"Varicella202401002"}' WHERE id = 29;

-- id=30 鼻喷流感减毒活疫苗（1针/年）
UPDATE vaccine_info SET batch_numbers = '{"1":"LAIV202401001"}' WHERE id = 30;

-- id=31 狂犬病疫苗（5针）
UPDATE vaccine_info SET batch_numbers = '{"1":"Rabies202401001","2":"Rabies202401002","3":"Rabies202401003","4":"Rabies202401004","5":"Rabies202401005"}' WHERE id = 31;

-- 查看结果
SELECT id, vaccine_code, vaccine_name, dose_count, batch_numbers FROM vaccine_info WHERE deleted = 0;
