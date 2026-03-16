package com.vaccine.model.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 收费登记DTO（线下收费记录）
 */
@Data
public class PaymentRecordDTO {

    /**
     * 预约记录ID
     */
    private Long appointmentId;

    /**
     * 实际收费金额（线下收取，系统仅记录）
     */
    private BigDecimal paymentAmount;

    /**
     * 备注
     */
    private String remark;
}
