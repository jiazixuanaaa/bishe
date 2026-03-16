-- 为预约记录表添加疫苗批次号字段
ALTER TABLE appointment_record ADD COLUMN batch_number VARCHAR(50) DEFAULT NULL COMMENT '疫苗批次号' AFTER vaccine_name;
