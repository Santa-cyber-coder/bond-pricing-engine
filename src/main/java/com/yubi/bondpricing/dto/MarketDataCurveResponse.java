package com.yubi.bondpricing.dto;

import java.time.LocalDate;
import java.util.List;

public record MarketDataCurveResponse(
        String source,
        String rateType,
        String compounding,
        LocalDate observationDate,
        int pointCount,
        List<ZeroRatePointResponse> points) {

    public MarketDataCurveResponse {
        points = List.copyOf(points);
    }
}