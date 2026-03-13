package org.example.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.example.pages.FlightListPage;
import org.example.pages.HomePage;
import org.example.utils.JsonDataReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.HashMap;

@Epic("Critical Path")
@Feature("Booking Flow")
public class CriticalPathTest extends BaseTest {
    private static final Logger logger = LoggerFactory.getLogger(CriticalPathTest.class);

    @DataProvider(name = "flightSearchData")
    public Object[][] provideFlightSearchData() throws IOException {
        String filePath = System.getProperty("user.dir") + "//src//test//resources//testdata//flightData.json";
        return JsonDataReader.getJsonData(filePath);
    }

    @Test(description = "Verify flight booking critical path", dataProvider = "flightSearchData")
    @Story("User searches and proceeds to booking page")
    @Description("This test verifies the critical path from search to passenger details page.")
    public void testFlightBookingFlow(HashMap<String, String> input) throws InterruptedException {
        HomePage homePage = new HomePage(driver);
        FlightListPage flightListPage = new FlightListPage(driver);

        homePage.acceptCookies();
        homePage.selectFlightTab();
        homePage.selectRoundTrip();
        
        homePage.selectOriginFromPopular(input.get("originId")); 
        homePage.selectDestinationFromPopular(input.get("destId")); 
        homePage.selectDepartureDate(input.get("depDate"));
        homePage.selectReturnDate(input.get("retDate"));
        
        homePage.clickFindButton();
        
        flightListPage.switchToNewTab();
        flightListPage.waitForResults();
        
        flightListPage.applyDepartureTimeFilter("10:00", "18:00");
        flightListPage.applyAirlineFilter("TK");
        
        flightListPage.selectFirstFlightAndProceed();
        
        String currentUrl = driver.getCurrentUrl();
        logger.info("Final URL: {}", currentUrl);
        
        boolean isBookingPage = currentUrl.contains("passenger-details") 
                             || currentUrl.contains("checkout") 
                             || currentUrl.contains("reservation")
                             || currentUrl.contains("rezervasyon");
        
        saveScreenshot("BookingPageResult");
        
        Assert.assertTrue(isBookingPage, "Failed to navigate to booking page. Current URL: " + currentUrl);
    }
}
