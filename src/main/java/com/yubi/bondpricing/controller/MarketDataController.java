package com.yubi.bondpricing.controller;

import com.yubi.bondpricing.dto.MarketDataCurveResponse;
import com.yubi.bondpricing.dto.ZeroRatePointResponse;
import com.yubi.bondpricing.marketdata.FederalReserveYieldCurveLoader.LoadedCurve;
import com.yubi.bondpricing.marketdata.ZeroRatePoint;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/market-data")
public class MarketDataController {

    private static final String SOURCE =
            "https://www.federalreserve.gov/data/yield-curve-tables/feds200628.csv";

    private final LoadedCurve loadedCurve;

    public MarketDataController(LoadedCurve loadedCurve) {
        this.loadedCurve = loadedCurve;
    }

    @GetMapping("/curve/latest")
    public MarketDataCurveResponse getLatestCurve() {

        List<ZeroRatePointResponse> points =
                loadedCurve.curve()
                        .getPoints()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return new MarketDataCurveResponse(
                SOURCE,
                "Treasury zero-coupon yield",
                "Continuously compounded",
                loadedCurve.observationDate(),
                points.size(),
                points
        );
    }

    private ZeroRatePointResponse toResponse(ZeroRatePoint point) {
        return new ZeroRatePointResponse(
                point.getMaturityInYears(),
                point.getZeroRate()
        );
    }
}