package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class HomePage {
    private static final Logger logger = LoggerFactory.getLogger(HomePage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cookieAcceptButton = By.id("onetrust-accept-btn-handler");
    private final By flightTab = By.cssSelector("button[data-testid='endesign-search-form-tab-button-0']");
    private final By roundTripRadio = By.cssSelector("[data-testid='search-round-trip-input']");
    
    // Proven Locators
    private final By originInput = By.xpath("//input[contains(@data-testid, 'origin')]");
    private final By destinationInput = By.cssSelector("[data-testid='flight-destination-input-comp']");

    private final By departureDateInput = By.cssSelector("input[data-testid='enuygun-homepage-flight-departureDate-datepicker-input']");
    private final By returnDateInput = By.cssSelector("input[data-testid='enuygun-homepage-flight-returnDate-datepicker-input']");
    
    private final By submitButton = By.cssSelector("button[data-testid='enuygun-homepage-flight-submitButton']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void acceptCookies() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement acceptBtn = shortWait.until(ExpectedConditions.visibilityOfElementLocated(cookieAcceptButton));
            acceptBtn.click();
            logger.info("Cookies accepted.");
        } catch (Exception e) {
            logger.info("Cookie banner not found or skipped.");
        }
    }

    public void selectFlightTab() {
        try {
            WebElement tab = wait.until(ExpectedConditions.presenceOfElementLocated(flightTab));
            safeClick(tab);
            logger.info("Flight tab selected.");
        } catch (Exception e) {
            logger.warn("Could not click Flight Tab: {}", e.getMessage());
        }
    }

    public void selectRoundTrip() {
        try {
            logger.info("Attempting to select Round Trip (Direct JS)...");
            WebElement radio = wait.until(ExpectedConditions.presenceOfElementLocated(roundTripRadio));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", radio);
            // DIRECT JS CLICK - No safeClick wait
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
            logger.info("Round trip selected.");
        } catch (Exception e) {
            logger.error("Could not select Round Trip: {}", e.getMessage());
            throw e;
        }
    }

    public void selectOriginFromPopular(String originTestId) {
        logger.info("Attempting to select Origin...");
        
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(originInput));
        safeClick(input);
        logger.info("Origin input clicked.");
        
        try {
            Thread.sleep(500); 
            
            By originCity = By.cssSelector("[data-testid='" + originTestId + "']");
            WebElement cityOption = wait.until(ExpectedConditions.visibilityOfElementLocated(originCity));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", cityOption);
            // Using JS click for list item to be faster
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cityOption);
            logger.info("Origin city selected: {}", originTestId);
        } catch (Exception e) {
             logger.error("Failed to select origin city: {}", e.getMessage());
             throw new RuntimeException(e);
        }
    }

    public void selectDestinationFromPopular(String destinationTestId) {
        logger.info("Attempting to select Destination...");
        
        try {
            Thread.sleep(500); 
            
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(destinationInput));
            safeClick(input);
            logger.info("Destination input clicked.");
            Thread.sleep(500); 
            
            By destinationCity = By.cssSelector("[data-testid='" + destinationTestId + "']");
            WebElement cityOption = wait.until(ExpectedConditions.visibilityOfElementLocated(destinationCity));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", cityOption);
            // Using JS click for list item
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cityOption);
            logger.info("Destination city selected: {}", destinationTestId);
            
        } catch (Exception e) {
             logger.error("Failed to select destination city: {}", e.getMessage());
             throw new RuntimeException(e);
        }
    }

    public void selectDepartureDate(String date) {
        logger.info("Attempting to select Departure Date: {}", date);
        try {
            WebElement dateInput = wait.until(ExpectedConditions.elementToBeClickable(departureDateInput));
            safeClick(dateInput);
            logger.info("Departure date input clicked.");
        } catch (Exception e) {
            logger.warn("Failed to click departure date input directly. Trying JS...");
            WebElement dateInput = driver.findElement(departureDateInput);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dateInput);
        }
        
        By dateElement = By.cssSelector("button[title='" + date + "']");
        try {
             WebElement dayButton = wait.until(ExpectedConditions.visibilityOfElementLocated(dateElement));
             // Using JS click for date button
             ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dayButton);
             logger.info("Departure date selected: {}", date);
        } catch (Exception e) {
             logger.error("Could not find date button in calendar: {}", date);
             throw new RuntimeException(e);
        }
    }

    public void selectReturnDate(String date) {
        logger.info("Attempting to select Return Date: {}", date);
        try {
            WebElement dateInput = wait.until(ExpectedConditions.elementToBeClickable(returnDateInput));
            safeClick(dateInput);
            logger.info("Return date input clicked.");
            Thread.sleep(500); 
        } catch (Exception e) {
            logger.warn("Failed to click return date input directly. Trying JS...");
            WebElement dateInput = driver.findElement(returnDateInput);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dateInput);
        }
        
        By dateElement = By.cssSelector("button[title='" + date + "']");
        try {
            WebElement dayButton = wait.until(ExpectedConditions.visibilityOfElementLocated(dateElement));
            // Using JS click for date button
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dayButton);
            logger.info("Return date selected: {}", date);
        } catch (Exception e) {
             logger.error("Return date element not found in calendar: {}", date);
             throw new RuntimeException(e);
        }
    }

    public void clickFindButton() {
        logger.info("Clicking Find Button...");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(submitButton));
        // Direct JS click for Find Button
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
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
