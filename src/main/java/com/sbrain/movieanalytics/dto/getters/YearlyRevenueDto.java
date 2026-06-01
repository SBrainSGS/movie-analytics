package com.sbrain.movieanalytics.dto.getters;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class YearlyRevenueDto {
    private Integer year;
    private Map<String, Double> revenue;
}
