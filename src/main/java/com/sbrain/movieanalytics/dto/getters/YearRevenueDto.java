package com.sbrain.movieanalytics.dto.getters;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class YearRevenueDto {
    private Double totalRevenue;
    private Double difference;
}