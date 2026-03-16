package com.vaccine.model.vo;

import lombok.Data;

@Data
public class StatisticsChartVO {
    private ChartDataVO monthlyTrend;
    private ChartDataVO vaccineTypeDist;
    private ChartDataVO appointmentStatusDist;
    private Long totalRecords;
    private Long totalChildren;
    private Long totalAppointments;
}
