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

@Epic("Flight Search")
@Feature("Basic Search")
public class FlightSearchTest extends BaseTest {

    @DataProvider(name = "flightSearchData")
    public Object[][] provideFlightSearchData() throws IOException {
        String filePath = System.getProperty("user.dir") + "//src//test//resources//testdata//flightData.json";
        return JsonDataReader.getJsonData(filePath);
    }

    @Test(description = "Verify flight search functionality with time filtering", dataProvider = "flightSearchData")
    @Story("User searches for a flight and applies time filter")
    @Description("This test verifies that flights are correctly filtered by departure time.")
    public void testFlightSearchWithTimeFilter(HashMap<String, String> input) throws InterruptedException {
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
        
        flightListPage.switchToNewTab();
        flightListPage.waitForResults();
        flightListPage.applyDepartureTimeFilter("10:00", "18:00");
        
        Assert.assertTrue(flightListPage.getFlightList().size() > 0, "No flights found within the specified time range.");
        
        List<String> timeErrors = flightListPage.getFlightsOutsideTimeRange(10, 18);
        if (!timeErrors.isEmpty()) {
            Assert.fail("Flights found outside time range:\n" + String.join("\n", timeErrors));
        }
        
        List<String> routeErrors = flightListPage.getFlightsWithWrongRoute("IST", "SAW", "ESB");
        if (!routeErrors.isEmpty()) {
             Assert.fail("Flights found with wrong route:\n" + String.join("\n", routeErrors));
        }
    }
}
