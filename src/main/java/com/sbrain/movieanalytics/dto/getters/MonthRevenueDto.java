package com.sbrain.movieanalytics.dto.getters;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthRevenueDto {
    private Integer year;
    private Integer month;
    private Double revenue;
}
