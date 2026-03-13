package org.example.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.example.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Verification")
@Feature("Screenshot Mechanism")
public class FailureTest extends BaseTest {

    @Test(description = "Intentionally failing test to verify screenshot capture")
    @Story("Verify that a screenshot is taken when a test fails")
    @Description("This test will navigate to the homepage and then intentionally fail to trigger the screenshot capture.")
    public void testScreenshotOnFailure() {
        // Just verify we are on the page (so we have something to screenshot)
        Assert.assertNotNull(driver.getTitle(), "Title should not be null");
        
        // Force Failure
        Assert.fail("This is a deliberate failure to check if a screenshot is attached to the Allure report.");
    }
}
