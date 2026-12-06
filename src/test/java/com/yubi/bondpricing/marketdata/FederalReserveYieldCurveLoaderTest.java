
package com.yubi.bondpricing.marketdata;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FederalReserveYieldCurveLoaderTest {

    private final FederalReserveYieldCurveLoader loader =
            new FederalReserveYieldCurveLoader();

    @Test
    void shouldLoadLatestCompleteCurveAndSkipIncompleteRows()
            throws IOException {

        String csv = dataset(
                row("2026-11-26", 0),
                row("2026-11-27", 0),
                row("2026-11-28", 10)
        );

        FederalReserveYieldCurveLoader.LoadedCurve result =
                loader.loadLatest(input(csv));

        assertEquals(
                LocalDate.of(2026, 11, 27),
                result.observationDate()
        );

        assertEquals(30, result.curve().getPoints().size());
    }

    @Test
    void shouldConvertPercentageValuesIntoDecimalRates()
            throws IOException {

        String csv = dataset(row("2026-11-27", 0));

        FederalReserveYieldCurveLoader.LoadedCurve result =
                loader.loadLatest(input(csv));

        assertEquals(
                0,
                new BigDecimal("0.01").compareTo(
                        result.curve().getZeroRate(
                                BigDecimal.ONE
                        )
                )
        );

        assertEquals(
                0,
                new BigDecimal("0.30").compareTo(
                        result.curve().getZeroRate(
                                BigDecimal.valueOf(30)
                        )
                )
        );
    }

    @Test
    void shouldInterpolateLoadedCurve()
            throws IOException {

        String csv = dataset(row("2026-11-27", 0));

        FederalReserveYieldCurveLoader.LoadedCurve result =
                loader.loadLatest(input(csv));

        BigDecimal interpolated =
                result.curve().getZeroRate(
                        new BigDecimal("1.5")
                );

        assertEquals(
                0,
                new BigDecimal("0.015").compareTo(interpolated)
        );
    }

    @Test
    void shouldFailWhenNoCompleteCurveExists() {

        String csv = dataset(
                row("2026-11-27", 10),
                row("2026-11-28", 20)
        );

        assertThrows(
                IOException.class,
                () -> loader.loadLatest(input(csv))
        );
    }

    @Test
    void shouldRejectDatasetWithMissingRequiredColumn() {

        String csv = "Date,SVENY01,SVENY02\n"
                + "2026-11-27,4.5,4.6\n";

        assertThrows(
                IOException.class,
                () -> loader.loadLatest(input(csv))
        );
    }

    private ByteArrayInputStream input(String csv) {
        return new ByteArrayInputStream(
                csv.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String dataset(String... rows) {

        StringBuilder csv = new StringBuilder();

        csv.append("Federal Reserve test dataset\n");
        csv.append("Date");

        for (int year = 1; year <= 30; year++) {
            csv.append(",SVENY")
                    .append(String.format("%02d", year));
        }

        csv.append("\n");

        for (String row : rows) {
            csv.append(row).append("\n");
        }

        return csv.toString();
    }

    private String row(String date, int missingYear) {

        StringBuilder row = new StringBuilder(date);

        for (int year = 1; year <= 30; year++) {

            row.append(",");

            if (year == missingYear) {
                row.append("NA");
            } else {
                row.append(year).append(".0000");
            }
        }

        return row.toString();
    }
}
