package org.example.tests;

import com.opencsv.CSVWriter;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.example.pages.FlightListPage;
import org.example.pages.HomePage;
import org.example.utils.JsonDataReader;
import org.example.utils.ReportGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

@Epic("Data Analysis")
@Feature("Flight Data Extraction")
public class FlightDataAnalysisTest extends BaseTest {
    private static final Logger logger = LoggerFactory.getLogger(FlightDataAnalysisTest.class);

    @DataProvider(name = "flightAnalysisData")
    public Object[][] provideFlightAnalysisData() throws IOException {
        String filePath = System.getProperty("user.dir") + "//src//test//resources//testdata//case4Data.json";
        return JsonDataReader.getJsonData(filePath);
    }

    @Test(description = "Extract and analyze flight data", dataProvider = "flightAnalysisData")
    @Story("User searches for flights, extracts data to CSV and analyzes it")
    @Description("This test extracts flight data for Istanbul - Nicosia route, saves to CSV, and performs analysis.")
    public void testFlightDataExtractionAndAnalysis(HashMap<String, String> input) {
        HomePage homePage = new HomePage(driver);
        FlightListPage flightListPage = new FlightListPage(driver);

        homePage.acceptCookies();
        homePage.selectFlightTab();
        homePage.selectRoundTrip();
        
        String originId = input.get("originId");
        String destId = input.get("destId");
        String depDate = input.get("depDate");
        String retDate = input.get("retDate");
        
        homePage.selectOriginFromPopular(originId); 
        homePage.selectDestinationFromPopular(destId); 
        homePage.selectDepartureDate(depDate);
        homePage.selectReturnDate(retDate);
        
        homePage.clickFindButton();
        
        flightListPage.switchToNewTab();
        flightListPage.waitForResults();
        
        // Extract raw data from page
        List<String> rawFlightData = flightListPage.extractFlightData();
        
        if (rawFlightData.isEmpty()) {
            Assert.fail("No flight data extracted! Check locators or page state.");
        }
        
        // Dynamic File Name based on inputs
        String timestamp = String.valueOf(System.currentTimeMillis());
        String csvFile = "flights_analysis_" + depDate + "_" + timestamp + ".csv";
        String reportFile = "flight_report_" + depDate + "_" + timestamp + ".html";
        
        try (
            FileOutputStream fos = new FileOutputStream(csvFile);
            OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
            CSVWriter writer = new CSVWriter(osw)
        ) {
            // Write BOM for Excel compatibility (Optional but recommended)
            fos.write(0xef);
            fos.write(0xbb);
            fos.write(0xbf);

            writer.writeNext(new String[]{"Airline", "Departure", "Arrival", "Price", "Duration"});
            for (String flight : rawFlightData) {
                writer.writeNext(flight.split(","));
            }
            logger.info("Flight data saved to {}", csvFile);
        } catch (IOException e) {
            logger.error("Failed to write to CSV file", e);
            Assert.fail("Failed to write to CSV file.");
        }
        
        // Analyze Data
        analyzeFlightData(rawFlightData);
        
        // Generate Visual Report
        ReportGenerator.generateHtmlReport(csvFile, reportFile);
    }
    
    private void analyzeFlightData(List<String> flightData) {
        List<Double> prices = new ArrayList<>();
        
        for (String flight : flightData) {
            String[] parts = flight.split(",");
            if (parts.length > 3) {
                try {
                    String priceStr = parts[3].replaceAll("[^0-9.]", "").replace(",", ".");
                    if (!priceStr.isEmpty()) {
                         prices.add(Double.parseDouble(priceStr));
                    }
                } catch (NumberFormatException e) {
                    logger.warn("Error parsing price: {}", parts[3]);
                }
            }
        }
        
        if (!prices.isEmpty()) {
            double min = Collections.min(prices);
            double max = Collections.max(prices);
            double avg = prices.stream().mapToDouble(val -> val).average().orElse(0.0);
            
            logger.info("--- Price Analysis Results ---");
            logger.info("Minimum Price: {:.2f}", min);
            logger.info("Maximum Price: {:.2f}", max);
            logger.info("Average Price: {:.2f}", avg);
        } else {
            logger.warn("No valid price data available for analysis.");
        }
    }
}
