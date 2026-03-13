package org.example.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class ReportGenerator {
    private static final Logger logger = LoggerFactory.getLogger(ReportGenerator.class);

    static class FlightInfo {
        String airline;
        String departureTime;
        double price;
        String duration;

        public FlightInfo(String airline, String departureTime, double price, String duration) {
            this.airline = airline;
            this.departureTime = departureTime;
            this.price = price;
            this.duration = duration;
        }
    }

    public static void generateHtmlReport(String csvPath, String reportPath) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(csvPath), StandardCharsets.UTF_8);
            List<FlightInfo> flights = new ArrayList<>();

            for (String line : lines.stream().skip(1).collect(Collectors.toList())) {
                try {
                    // CSV parsing: Handle potential quotes if CSVWriter added them
                    String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    
                    if (parts.length >= 4) {
                        String airline = parts[0].replace("\"", "");
                        String departure = parts[1].replace("\"", "");
                        String priceStr = parts[3].replaceAll("[^0-9.]", "");
                        double price = Double.parseDouble(priceStr);
                        String duration = parts.length > 4 ? parts[4].replace("\"", "") : "";
                        flights.add(new FlightInfo(airline, departure, price, duration));
                    }
                } catch (Exception e) {
                    logger.warn("Skipping invalid line: {}", line);
                }
            }

            if (flights.isEmpty()) return;

            Map<String, List<Double>> airlinePrices = new HashMap<>();
            for (FlightInfo f : flights) {
                airlinePrices.computeIfAbsent(f.airline, k -> new ArrayList<>()).add(f.price);
            }

            StringBuilder airlineLabels = new StringBuilder();
            StringBuilder minData = new StringBuilder();
            StringBuilder maxData = new StringBuilder();
            StringBuilder avgData = new StringBuilder();

            for (Map.Entry<String, List<Double>> entry : airlinePrices.entrySet()) {
                String airline = entry.getKey();
                List<Double> prices = entry.getValue();
                double min = Collections.min(prices);
                double max = Collections.max(prices);
                double avg = prices.stream().mapToDouble(val -> val).average().orElse(0.0);

                airlineLabels.append("'").append(airline).append("',");
                minData.append(min).append(",");
                maxData.append(max).append(",");
                avgData.append(String.format(Locale.US, "%.2f", avg)).append(",");
            }

            Map<String, List<Double>> timeSlotPrices = new HashMap<>();
            String[] slots = {"00:00-06:00", "06:00-12:00", "12:00-18:00", "18:00-24:00"};
            for (String slot : slots) timeSlotPrices.put(slot, new ArrayList<>());

            for (FlightInfo f : flights) {
                int hour = Integer.parseInt(f.departureTime.split(":")[0]);
                if (hour < 6) timeSlotPrices.get(slots[0]).add(f.price);
                else if (hour < 12) timeSlotPrices.get(slots[1]).add(f.price);
                else if (hour < 18) timeSlotPrices.get(slots[2]).add(f.price);
                else timeSlotPrices.get(slots[3]).add(f.price);
            }

            StringBuilder heatmapLabels = new StringBuilder();
            StringBuilder heatmapData = new StringBuilder();
            for (String slot : slots) {
                List<Double> prices = timeSlotPrices.get(slot);
                double avg = prices.isEmpty() ? 0 : prices.stream().mapToDouble(val -> val).average().orElse(0.0);
                heatmapLabels.append("'").append(slot).append("',");
                heatmapData.append(String.format(Locale.US, "%.2f", avg)).append(",");
            }

            FlightInfo bestFlight = flights.stream().min(Comparator.comparingDouble(f -> f.price)).orElse(null);

            String htmlContent = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "    <meta charset=\"UTF-8\">\n" + // UTF-8 Meta Tag Added
                    "    <title>Flight Analysis Report</title>\n" +
                    "    <script src=\"https://cdn.jsdelivr.net/npm/chart.js\"></script>\n" +
                    "    <style>" +
                    "       body { font-family: sans-serif; padding: 20px; }" +
                    "       .card { border: 1px solid #ddd; padding: 15px; margin-bottom: 20px; border-radius: 5px; }" +
                    "       .highlight { color: green; font-weight: bold; }" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "    <h1>Flight Price Analysis Report</h1>\n" +
                    "    <p>Data Source: " + csvPath + "</p>\n" +
                    "    \n" +
                    "    <div class=\"card\">\n" +
                    "        <h2>Most Cost-Effective Flight</h2>\n" +
                    "        <p>Airline: <span class=\"highlight\">" + (bestFlight != null ? bestFlight.airline : "N/A") + "</span></p>\n" +
                    "        <p>Price: <span class=\"highlight\">" + (bestFlight != null ? bestFlight.price : "0") + " TL</span></p>\n" +
                    "        <p>Departure: " + (bestFlight != null ? bestFlight.departureTime : "-") + "</p>\n" +
                    "    </div>\n" +
                    "\n" +
                    "    <div class=\"card\">\n" +
                    "        <h2>Price Statistics by Airline</h2>\n" +
                    "        <canvas id=\"airlineChart\"></canvas>\n" +
                    "    </div>\n" +
                    "    \n" +
                    "    <div class=\"card\">\n" +
                    "        <h2>Price Heatmap (Avg Price by Time Slot)</h2>\n" +
                    "        <canvas id=\"heatmapChart\"></canvas>\n" +
                    "    </div>\n" +
                    "\n" +
                    "    <script>\n" +
                    "        new Chart(document.getElementById('airlineChart'), {\n" +
                    "            type: 'bar',\n" +
                    "            data: {\n" +
                    "                labels: [" + airlineLabels + "],\n" +
                    "                datasets: [\n" +
                    "                    { label: 'Min Price', data: [" + minData + "], backgroundColor: 'rgba(75, 192, 192, 0.6)' },\n" +
                    "                    { label: 'Avg Price', data: [" + avgData + "], backgroundColor: 'rgba(54, 162, 235, 0.6)' },\n" +
                    "                    { label: 'Max Price', data: [" + maxData + "], backgroundColor: 'rgba(255, 99, 132, 0.6)' }\n" +
                    "                ]\n" +
                    "            },\n" +
                    "            options: { responsive: true, scales: { y: { beginAtZero: true } } }\n" +
                    "        });\n" +
                    "\n" +
                    "        new Chart(document.getElementById('heatmapChart'), {\n" +
                    "            type: 'bar',\n" +
                    "            data: {\n" +
                    "                labels: [" + heatmapLabels + "],\n" +
                    "                datasets: [{\n" +
                    "                    label: 'Average Price',\n" +
                    "                    data: [" + heatmapData + "],\n" +
                    "                    backgroundColor: [\n" +
                    "                        'rgba(255, 206, 86, 0.6)', 'rgba(75, 192, 192, 0.6)', \n" +
                    "                        'rgba(153, 102, 255, 0.6)', 'rgba(255, 159, 64, 0.6)'\n" +
                    "                    ]\n" +
                    "                }]\n" +
                    "            },\n" +
                    "            options: { \n" +
                    "               indexAxis: 'y', \n" + 
                    "               scales: { x: { beginAtZero: true } }\n" +
                    "            }\n" +
                    "        });\n" +
                    "    </script>\n" +
                    "</body>\n" +
                    "</html>";

            // Use OutputStreamWriter with UTF-8
            try (
                FileOutputStream fos = new FileOutputStream(reportPath);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)
            ) {
                writer.write(htmlContent);
                logger.info("Detailed HTML Report generated: {}", reportPath);
            }

        } catch (IOException e) {
            logger.error("Error generating report", e);
        }
    }
}
