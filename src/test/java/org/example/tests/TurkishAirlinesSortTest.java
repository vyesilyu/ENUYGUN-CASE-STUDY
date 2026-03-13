package org.example.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.example.pages.FlightListPage;
import org.example.pages.HomePage;
import org.example.utils.JsonDataReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

@Epic("Price Sorting")
@Feature("Turkish Airlines Sort")
public class TurkishAirlinesSortTest extends BaseTest {

    @DataProvider(name = "flightSearchData")
    public Object[][] provideFlightSearchData() throws IOException {
        String filePath = System.getProperty("user.dir") + "//src//test//resources//testdata//flightData.json";
        return JsonDataReader.getJsonData(filePath);
    }

    @Test(description = "Validate price sorting functionality for specific airline", dataProvider = "flightSearchData")
    @Story("User searches for flights, filters by THY and checks sorting")
    @Description("This test verifies that prices are sorted in ascending order and only THY flights are displayed.")
    public void testTurkishAirlinesPriceSort(HashMap<String, String> input) throws InterruptedException {
        HomePage homePage = new HomePage(driver);
        FlightListPage flightListPage = new FlightListPage(driver);

        homePage.acceptCookies();
        homePage.selectFlightTab();
        homePage.selectRoundTrip();
        
        // Using data from JSON
        homePage.selectOriginFromPopular(input.get("originId")); 
        homePage.selectDestinationFromPopular(input.get("destId")); 
        homePage.selectDepartureDate(input.get("depDate"));
        homePage.selectReturnDate(input.get("retDate"));
        
        homePage.clickFindButton();
        
        // Switch to the new tab where flight results are displayed
        flightListPage.switchToNewTab();

        flightListPage.waitForResults();
        flightListPage.applyDepartureTimeFilter("10:00", "18:00");
        
        // Apply THY Filter (Using ID prefix "TK")
        flightListPage.applyAirlineFilter("TK");
        
        // Validation 1: Only THY Flights
        List<String> airlineErrors = flightListPage.getFlightsNotByAirline("Türk Hava Yolları");
        if (!airlineErrors.isEmpty()) {
            Assert.fail("Flights found from other airlines:\n" + String.join("\n", airlineErrors));
        }
        
        // Validation 2: Price Sorting (Ascending)
        List<String> priceErrors = flightListPage.getFlightsWithPriceNotSortedAscending();
        if (!priceErrors.isEmpty()) {
            Assert.fail("Flights are not sorted by price ascending:\n" + String.join("\n", priceErrors));
        }
    }
}
