package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FlightListPage {
    private static final Logger logger = LoggerFactory.getLogger(FlightListPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By flightCard = By.cssSelector("[data-flight-id]");
    private final By departureReturnTimeFilter = By.cssSelector("div.ctx-filter-departure-return-time.card-header");
    private final By sliderHandle1 = By.cssSelector(".rc-slider-handle-1");
    private final By sliderHandle2 = By.cssSelector(".rc-slider-handle-2");
    private final By sliderTrack = By.cssSelector(".rc-slider-rail");

    private final By priceSortButton = By.cssSelector("button[data-testid='sort-price']");
    private final By airlineFilterHeader = By.cssSelector("div.ctx-filter-airline.card-header");

    private final By airportSteps = By.cssSelector("[data-testid='airportSummarySteps'] .itemAirport");
    private final By flightAirlineName = By.cssSelector(".summary-marketing-airlines");
    private final By flightPriceInfo = By.cssSelector("[data-testid='flightInfoPrice']");
    
    // Case 4 Extra Locators
    private final By departureTimeInfo = By.cssSelector("[data-testid='departureTime']");
    private final By arrivalTimeInfo = By.cssSelector("[data-testid='arrivalTime']");
    private final By durationInfo = By.cssSelector("[data-testid='departureFlightTime']");
    
    // Critical Path Locators
    private final By selectButton = By.cssSelector(".action-select-btn");
    private final By extraFlyPackage = By.cssSelector("div[data-no='1'] .radio-input");
    private final By providerSelectBtn = By.cssSelector("[data-testid='providerSelectBtn']");
    private final By ecoFlyPackage = By.cssSelector("[data-testid='returnProviderPackageItemEco Fly']");
    private final By returnFlightList = By.cssSelector("div.flight-list.flight-list-return");

    public FlightListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void switchToNewTab() {
        String currentHandle = driver.getWindowHandle();
        logger.info("Current Window Handle: {}", currentHandle);
        try {
            wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        } catch (Exception e) {
            logger.warn("Timeout waiting for new tab. Checking windows manually...");
        }
        
        Set<String> handles = driver.getWindowHandles();
        logger.info("Total Windows: {}", handles.size());
        
        if (handles.size() > 1) {
            for (String handle : handles) {
                if (!handle.equals(currentHandle)) {
                    driver.switchTo().window(handle);
                    logger.info("Switched to new tab: {}", driver.getTitle());
                    break;
                }
            }
        } else {
            logger.warn("No new tab found. Staying on current tab.");
        }
    }

    public void waitForResults() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(flightCard));
            logger.info("Flight results loaded.");
        } catch (Exception e) {
            logger.warn("Warning: Flight results might not be fully loaded.");
        }
    }

    public void applyDepartureTimeFilter(String startHour, String endHour) throws InterruptedException {
        logger.info("Applying Departure Time Filter: {} - {}", startHour, endHour);
        boolean filterFound = false;
        WebElement filterHeader = null;
        Actions actions = new Actions(driver);
        ((JavascriptExecutor) driver).executeScript("window.focus();");
        
        for (int i = 0; i < 5; i++) {
            try {
                filterHeader = driver.findElement(departureReturnTimeFilter);
                if (filterHeader.isDisplayed()) { filterFound = true; break; }
            } catch (Exception e) {}
            logger.debug("Scrolling down using PAGE_DOWN...");
            actions.sendKeys(Keys.PAGE_DOWN).perform();
            try { Thread.sleep(500); } catch (InterruptedException e) {}
        }
        
        if (!filterFound) {
             try {
                 ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight / 3)");
                 Thread.sleep(1000);
                 filterHeader = wait.until(ExpectedConditions.presenceOfElementLocated(departureReturnTimeFilter));
             } catch (Exception e) { 
                 logger.error("Could not find Departure Time Filter element.");
                 throw e; 
             }
        }

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", filterHeader);
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        safeClick(filterHeader);
        logger.info("Clicked filter header.");
        
        try {
            WebElement handle1 = wait.until(ExpectedConditions.visibilityOfElementLocated(sliderHandle1));
            WebElement track = driver.findElement(sliderTrack);
            int trackWidth = track.getSize().getWidth();
            double pixelsPerMinute = (double) trackWidth / 1440.0;
            int startMinutes = parseTimeToMinutes(startHour);
            int endMinutes = parseTimeToMinutes(endHour);
            int moveOffset1 = (int) (startMinutes * pixelsPerMinute);
            actions.clickAndHold(handle1).moveByOffset(moveOffset1, 0).release().perform();
            logger.info("Moved start handle by {} pixels.", moveOffset1);
            
            try { Thread.sleep(3000); } catch (InterruptedException e) {}
            
            WebElement handle2 = wait.until(ExpectedConditions.visibilityOfElementLocated(sliderHandle2));
            int diffMinutes = 1440 - endMinutes;
            int moveOffset2 = -1 * (int) (diffMinutes * pixelsPerMinute);
            actions.clickAndHold(handle2).moveByOffset(moveOffset2, 0).release().perform();
            logger.info("Moved end handle by {} pixels.", moveOffset2);
            
            try { Thread.sleep(3000); } catch (InterruptedException e) {} 
        } catch (Exception e) { 
            logger.error("Failed to manipulate slider: {}", e.getMessage());
            throw e; 
        }
    }

    public void applyAirlineFilter(String airlineId) {
        logger.info("Applying Airline Filter: {}", airlineId);
        Actions actions = new Actions(driver);
        WebElement header = null;
        try {
            header = wait.until(ExpectedConditions.presenceOfElementLocated(airlineFilterHeader));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", header);
            safeClick(header);
        } catch (Exception e) {
            logger.warn("Airline header not found directly, trying scroll...");
            actions.sendKeys(Keys.PAGE_DOWN).perform();
            header = wait.until(ExpectedConditions.elementToBeClickable(airlineFilterHeader));
            safeClick(header);
        }
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        
        By airlineCheckbox = By.id(airlineId + "airlines");
        try {
            WebElement checkbox = wait.until(ExpectedConditions.presenceOfElementLocated(airlineCheckbox));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", checkbox);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
            logger.info("Airline checkbox selected: {}", airlineId);
            try { Thread.sleep(3000); } catch (InterruptedException e) {}
        } catch (Exception e) { 
            logger.error("Could not select airline: {}", airlineId);
            throw new RuntimeException("Could not select airline: " + airlineId); 
        }
    }

    public void selectFirstFlightAndProceed() {
        logger.info("Starting Critical Path: Selecting Flights...");
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
            Thread.sleep(1000);
            
            List<WebElement> selectButtons = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(selectButton));
            if (selectButtons.isEmpty()) throw new RuntimeException("No select buttons found!");
            
            WebElement depSelectBtn = selectButtons.get(0);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", depSelectBtn);
            safeClick(depSelectBtn);
            logger.info("Departure flight selected.");
            Thread.sleep(2000); 
            
            try {
                WebElement packageRadio = wait.until(ExpectedConditions.elementToBeClickable(extraFlyPackage));
                safeClick(packageRadio);
                logger.info("Extra Fly package selected (data-no='1').");
            } catch (Exception e) {
                logger.warn("Could not find Extra Fly package by data-no='1', trying generic radio...");
                WebElement genericRadio = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".radio-input")));
                safeClick(genericRadio);
            }
            
            Thread.sleep(2000); 
            
            WebElement proceedBtn = wait.until(ExpectedConditions.elementToBeClickable(providerSelectBtn));
            safeClick(proceedBtn);
            logger.info("Clicked 'Seç ve İlerle' for Departure.");
            
            logger.info("Waiting for Return Flights List...");
            WebElement returnList = wait.until(ExpectedConditions.visibilityOfElementLocated(returnFlightList));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", returnList);
            Thread.sleep(1000);
            
            WebElement retSelectBtn = returnList.findElement(selectButton);
            safeClick(retSelectBtn);
            logger.info("Return flight selected.");
            
            Thread.sleep(2000);
            
            try {
                WebElement retPackage = wait.until(ExpectedConditions.elementToBeClickable(ecoFlyPackage));
                safeClick(retPackage);
                logger.info("Return package (Eco Fly) selected.");
            } catch (Exception e) {
                 WebElement genericRadio = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".radio-input")));
                 safeClick(genericRadio);
            }
            
            // Wait for navigation - Increased timeout to 30 seconds
            logger.info("Waiting for navigation to booking page...");
            WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(30));
            try {
                longWait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("rezervasyon"),
                    ExpectedConditions.urlContains("reservation"),
                    ExpectedConditions.urlContains("passenger-details"),
                    ExpectedConditions.urlContains("checkout")
                ));
                logger.info("Navigation successful. Current URL: {}", driver.getCurrentUrl());
            } catch (Exception e) {
                logger.warn("URL did not change within 30s timeout. Current: {}", driver.getCurrentUrl());
            }
            
        } catch (Exception e) {
            logger.error("Critical Path Failed: {}", e.getMessage());
            throw new RuntimeException("Critical Path Failed: " + e.getMessage());
        }
    }

    public List<String> getFlightsOutsideTimeRange(int startHour, int endHour) {
        List<String> errors = new ArrayList<>();
        List<WebElement> flights = getFlightList();
        logger.info("Verifying time range for {} flights...", flights.size());
        for (WebElement flight : flights) {
            String flightId = flight.getAttribute("data-flight-id");
            if (flightId != null) {
                try {
                    String[] parts = flightId.split(" ");
                    if (parts.length > 1) {
                        String timePart = parts[1].substring(0, 5);
                        int flightMinutes = parseTimeToMinutes(timePart);
                        if (flightMinutes < startHour * 60 || flightMinutes > endHour * 60) {
                            errors.add("Flight " + flightId + " is at " + timePart);
                            logger.error("Flight outside range: {} at {}", flightId, timePart);
                        }
                    }
                } catch (Exception e) {}
            }
        }
        return errors;
    }
    
    public List<String> getFlightsWithWrongRoute(String origin1, String origin2, String destination) {
        List<String> errors = new ArrayList<>();
        List<WebElement> flights = getFlightList();
        logger.info("Verifying route ({} or {} -> {}) for {} flights...", origin1, origin2, destination, flights.size());
        for (WebElement flight : flights) {
             try {
                 List<WebElement> airports = flight.findElements(airportSteps);
                 if (airports.size() >= 2) {
                     String flightOrigin = airports.get(0).getText().trim();
                     String flightDest = airports.get(airports.size() - 1).getText().trim();
                     String flightId = flight.getAttribute("data-flight-id");
                     if (!flightOrigin.contains(origin1) && !flightOrigin.contains(origin2)) {
                         errors.add("Flight " + flightId + " Origin Mismatch: " + flightOrigin);
                         logger.error("Flight Origin Mismatch: {} found {}", flightId, flightOrigin);
                     }
                     if (!flightDest.contains(destination)) {
                         errors.add("Flight " + flightId + " Destination Mismatch: " + flightDest);
                         logger.error("Flight Destination Mismatch: {} found {}", flightId, flightDest);
                     }
                 }
             } catch (Exception e) {}
        }
        return errors;
    }
    
    public List<String> getFlightsNotByAirline(String expectedAirlineName) {
        List<String> errors = new ArrayList<>();
        List<WebElement> flights = getFlightList();
        logger.info("Verifying airline {} for {} flights...", expectedAirlineName, flights.size());
        for (WebElement flight : flights) {
            try {
                WebElement airlineElement = flight.findElement(flightAirlineName);
                if (!airlineElement.getText().trim().contains(expectedAirlineName)) {
                    String flightId = flight.getAttribute("data-flight-id");
                    errors.add("Flight " + flightId + " Airline Mismatch: " + airlineElement.getText());
                    logger.error("Flight Airline Mismatch: {} found {}", flightId, airlineElement.getText());
                }
            } catch (Exception e) {}
        }
        return errors;
    }
    
    public List<String> getFlightsWithPriceNotSortedAscending() {
        List<String> errors = new ArrayList<>();
        List<WebElement> flights = getFlightList();
        List<Double> prices = new ArrayList<>();
        logger.info("Verifying price sorting for {} flights...", flights.size());
        for (WebElement flight : flights) {
            try {
                WebElement priceElement = flight.findElement(flightPriceInfo);
                String priceStr = priceElement.getAttribute("data-price");
                if (priceStr != null) prices.add(Double.parseDouble(priceStr));
            } catch (Exception e) {}
        }
        for (int i = 0; i < prices.size() - 1; i++) {
            if (prices.get(i) > prices.get(i + 1)) {
                errors.add("Price error: " + prices.get(i) + " > " + prices.get(i + 1));
                logger.error("Price sorting error at index {}: {} > {}", i, prices.get(i), prices.get(i + 1));
            }
        }
        return errors;
    }

    private int parseTimeToMinutes(String time) {
        try {
            String[] parts = time.trim().split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            return (hours * 60) + minutes;
        } catch (Exception e) { return 0; }
    }
    
    public void sortByPriceAscending() {
        wait.until(ExpectedConditions.elementToBeClickable(priceSortButton)).click();
    }

    public List<WebElement> getFlightList() {
        return driver.findElements(flightCard);
    }
    
    public List<String> extractFlightData() {
        List<String> flightData = new ArrayList<>();
        List<WebElement> flights = getFlightList();
        
        logger.info("Extracting data for {} flights...", flights.size());
        
        for (WebElement flight : flights) {
            try {
                String airline = flight.findElement(flightAirlineName).getText().trim();
                String departure = flight.findElement(departureTimeInfo).getText().trim();
                String arrival = flight.findElement(arrivalTimeInfo).getText().trim();
                String duration = flight.findElement(durationInfo).getText().trim();
                String price = flight.findElement(flightPriceInfo).getAttribute("data-price");
                
                String row = String.format("%s,%s,%s,%s,%s", 
                        airline.replace(",", " "), 
                        departure, 
                        arrival, 
                        price, 
                        duration.replace(",", " "));
                
                flightData.add(row);
            } catch (Exception e) {
                logger.warn("Error extracting data for a flight: {}", e.getMessage());
            }
        }
        return flightData;
    }
    
    private void safeClick(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            element.click();
        } catch (Exception e) {
            logger.warn("Standard click failed, trying JS click...");
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", element);
        }
    }
}
