package edu.uqu.seaguard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.nio.file.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties={"seaguard.monitor.enabled=false","spring.datasource.url=jdbc:h2:mem:browser;MODE=MySQL;DB_CLOSE_DELAY=-1"})
class BrowserWorkflowTest {
    @LocalServerPort int port;
    @Test void officerApprovesPendingPermit() throws Exception {
        ChromeOptions options=new ChromeOptions();
        options.addArguments("--headless=new","--window-size=1280,900");
        ChromeDriver browser=new ChromeDriver(options);
        try {
            WebDriverWait wait=new WebDriverWait(browser,Duration.ofSeconds(15));
            browser.get("http://localhost:"+port+"/login");
            capture(browser,"01-login");
            login(browser,wait,"owner","Owner@123");
            capture(browser,"02-owner-dashboard");
            browser.findElement(By.linkText("Request permit")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("boatId")));
            assertTrue(browser.findElement(By.xpath("//legend[contains(., 'Trip schedule')]")).isDisplayed());
            capture(browser,"03-permit-request");
            browser.get("http://localhost:"+port+"/owner/permits/1");
            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Manage passengers"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("passengerName")));
            capture(browser,"04-passenger-manifest");
            logout(browser,wait);
            login(browser,wait,"passenger","Passenger@123");
            capture(browser,"05-passenger-dashboard");
            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Review invitation"))).click();
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".invitation-status"),"Awaiting permit approval"));
            wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[name=confirm][value=true]"))).click();
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"),"Participation: confirmed"));
            browser.get("http://localhost:"+port+"/officer/dashboard");
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("h1"),"Access denied"));
            capture(browser,"09-forbidden");
            browser.get("http://localhost:"+port+"/passenger/dashboard");
            logout(browser,wait);
            login(browser,wait,"officer","Officer@123");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("alert-feed")));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("alert-feed"),"Overdue"));
            capture(browser,"08-alert-view");
            activateControl(browser, wait, By.cssSelector("[data-control=acknowledge]"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("alert-feed"),"Acknowledged"));
            activateControl(browser, wait, By.cssSelector(".alert-details summary"));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-details textarea")))
                    .sendKeys("Demo alert reviewed");
            activateControl(browser, wait, By.cssSelector("[data-control=resolve]"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("alert-feed-status"),"No unresolved alerts."));
            activateControl(browser, wait, By.linkText("Review permit"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".badge"),"PENDING"));
            capture(browser,"06-officer-review");
            activateControl(browser, wait, By.cssSelector("button[name=approve][value=true]"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".badge"),"APPROVED"));
            assertTrue(browser.findElement(By.cssSelector(".badge")).getText().contains("APPROVED"));
            activateControl(browser, wait, By.xpath("//button[text()='Activate trip']"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".badge"),"ACTIVE"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("[data-gps]"),"21.6200"));
            capture(browser,"07-active-trip");
            browser.executeCdpCommand("Emulation.setDeviceMetricsOverride",
                    Map.of("width", 390, "height", 844, "deviceScaleFactor", 1, "mobile", true));
            browser.get("http://localhost:"+port+"/officer/dashboard");
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("alert-feed-status"),"No unresolved alerts."));
            assertTrue((Boolean) browser.executeScript("""
                return window.innerWidth === 390 &&
                       document.querySelector('#attention-heading').getBoundingClientRect().top <
                       document.querySelector('.dashboard-summary').getBoundingClientRect().top &&
                       document.documentElement.scrollWidth === window.innerWidth;
                """));
        } finally {
            browser.quit();
        }
    }
    private void activateControl(ChromeDriver browser, WebDriverWait wait, By selector) {
        var control = wait.until(ExpectedConditions.elementToBeClickable(selector));
        browser.executeScript("arguments[0].click()", control);
    }
    private void login(ChromeDriver browser,WebDriverWait wait,String role,String password) {
        browser.findElement(By.name("email")).sendKeys(role+"@seaguard.local");
        browser.findElement(By.name("password")).sendKeys(password);
        browser.findElement(By.cssSelector("form button")).click();
        wait.until(ExpectedConditions.urlContains("/"+role+"/dashboard"));
    }
    private void logout(ChromeDriver browser,WebDriverWait wait) {
        browser.findElement(By.xpath("//button[text()='Sign out']")).click();
        wait.until(ExpectedConditions.urlContains("/login"));
    }
    private void capture(ChromeDriver browser,String name) throws Exception {
        Path dir=Path.of("docs","screenshots");
        Files.createDirectories(dir);
        Files.write(dir.resolve(name+".png"),browser.getScreenshotAs(OutputType.BYTES));
    }
}
