package com.sbrain.movieanalytics.dto.getters;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class YearDiffDto {
    private Number total;
    private Number difference;
}