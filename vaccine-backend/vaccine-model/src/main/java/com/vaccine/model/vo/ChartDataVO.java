package com.vaccine.model.vo;

import lombok.Data;
import java.util.List;

@Data
public class ChartDataVO {
    private List<String> labels;
    private List<Long> values;
}
