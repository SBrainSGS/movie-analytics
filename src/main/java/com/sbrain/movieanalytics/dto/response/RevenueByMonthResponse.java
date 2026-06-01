package com.sbrain.movieanalytics.dto.response;

import com.sbrain.movieanalytics.dto.getters.YearlyRevenueDto;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class RevenueByMonthResponse {
    private List<YearlyRevenueDto> result;
}
