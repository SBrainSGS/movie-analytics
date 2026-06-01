package com.sbrain.movieanalytics.dto.analytics;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AnalyticsResponseDto {
    private String name;
    private List<PointDto> series;
}
