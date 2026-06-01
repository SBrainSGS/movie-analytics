package com.sbrain.movieanalytics.dto.analytics;

import lombok.Data;

@Data
public class MinMaxFilter<T> {
    private T min;
    private T max;
}
