
package com.yubi.bondpricing.marketdata;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class FederalReserveYieldCurveLoader {

    private static final int MATURITY_COUNT = 30;

    public LoadedCurve loadLatest(InputStream inputStream)
            throws IOException {

        Objects.requireNonNull(
                inputStream,
                "Dataset input stream is required"
        );

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8))) {

            String headerLine;
            Map<String, Integer> columns = null;

            // Skip the Federal Reserve metadata until the CSV header.
            while ((headerLine = reader.readLine()) != null) {
                if (headerLine.startsWith("Date,")) {
                    columns = parseHeader(headerLine);
                    break;
                }
            }

            if (columns == null) {
                throw new IOException(
                        "Dataset CSV header beginning with Date, was not found"
                );
            }

            LoadedCurve latest = null;
            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] values = line.split(",", -1);

                if (values.length < columns.size()) {
                    continue;
                }

                LocalDate observationDate;

                try {
                    observationDate = LocalDate.parse(
                            values[columns.get("Date")].trim()
                    );
                } catch (RuntimeException exception) {
                    throw new IOException(
                            "Invalid observation date in dataset row",
                            exception
                    );
                }

                if (latest != null
                        && !observationDate.isAfter(
                                latest.observationDate())) {
                    continue;
                }

                List<ZeroRatePoint> points =
                        parseCompleteCurve(values, columns);

                // Never substitute zero for missing market observations.
                if (points == null) {
                    continue;
                }

                latest = new LoadedCurve(
                        observationDate,
                        new ZeroRateCurve(points)
                );
            }

            if (latest == null) {
                throw new IOException(
                        "No complete zero-coupon yield curve "
                                + "was found in the dataset"
                );
            }

            return latest;
        }
    }

    private Map<String, Integer> parseHeader(String headerLine)
            throws IOException {

        String[] headers = headerLine.split(",", -1);
        Map<String, Integer> columns = new HashMap<>();

        for (int i = 0; i < headers.length; i++) {
            columns.put(headers[i].trim(), i);
        }

        if (!columns.containsKey("Date")) {
            throw new IOException("Date column is missing");
        }

        for (int year = 1; year <= MATURITY_COUNT; year++) {

            String columnName = String.format(
                    "SVENY%02d",
                    year
            );

            if (!columns.containsKey(columnName)) {
                throw new IOException(
                        "Required zero-coupon yield column is missing: "
                                + columnName
                );
            }
        }

        return columns;
    }

    private List<ZeroRatePoint> parseCompleteCurve(
            String[] values,
            Map<String, Integer> columns) throws IOException {

        List<ZeroRatePoint> points =
                new ArrayList<>(MATURITY_COUNT);

        for (int year = 1; year <= MATURITY_COUNT; year++) {

            String columnName = String.format(
                    "SVENY%02d",
                    year
            );

            String rawValue =
                    values[columns.get(columnName)].trim();

            if (rawValue.isEmpty()
                    || rawValue.equalsIgnoreCase("NA")) {
                return null;
            }

            try {
                // Federal Reserve values are percentages.
                // Convert 4.50% into 0.0450.
                BigDecimal zeroRate = new BigDecimal(rawValue)
                        .movePointLeft(2);

                points.add(
                        new ZeroRatePoint(
                                BigDecimal.valueOf(year),
                                zeroRate
                        )
                );

            } catch (NumberFormatException exception) {
                throw new IOException(
                        "Invalid yield value in column "
                                + columnName + ": " + rawValue,
                        exception
                );
            }
        }

        return points;
    }

    public record LoadedCurve(
            LocalDate observationDate,
            ZeroRateCurve curve) {

        public LoadedCurve {
            Objects.requireNonNull(
                    observationDate,
                    "Observation date is required"
            );

            Objects.requireNonNull(
                    curve,
                    "Zero rate curve is required"
            );
        }
    }
}
