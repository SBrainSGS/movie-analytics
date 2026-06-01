package com.sbrain.movieanalytics.controller;

import com.sbrain.movieanalytics.service.TvSeriesImportService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/series")
public class TvSeriesController {

    private final TvSeriesImportService tvSeriesImportService;

    public TvSeriesController(TvSeriesImportService tvSeriesImportService) {
        this.tvSeriesImportService = tvSeriesImportService;
    }

    @PostMapping("/import")
    public void importSeries(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "2025") Integer year
    ) {
        tvSeriesImportService.importSeries(page, year);
    }
}
