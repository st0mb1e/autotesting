package qa.tests;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class UiTest {
    protected WebDriver driver;

    @AfterMethod(alwaysRun = true)
    public void closeSession(ITestResult result) {
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE && driver instanceof TakesScreenshot camera) {
                Path directory = Files.createDirectories(Path.of("build", "diagnostics"));
                String name = result.getName() + "-" + result.getStartMillis();
                Files.write(directory.resolve(name + ".png"), camera.getScreenshotAs(OutputType.BYTES));
                if (driver instanceof AndroidDriver) {
                    Files.writeString(directory.resolve(name + ".xml"), driver.getPageSource());
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save failure diagnostics: " + e.getMessage());
        } finally {
            driver.quit();
            driver = null;
        }
    }
}
