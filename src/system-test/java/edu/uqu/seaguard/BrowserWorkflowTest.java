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
            capture(browser,"03-permit-request");
            browser.get("http://localhost:"+port+"/owner/permits/1/manifest");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("passengerName")));
            capture(browser,"04-passenger-manifest");
            logout(browser,wait);
            login(browser,wait,"passenger","Passenger@123");
            capture(browser,"05-passenger-dashboard");
            browser.get("http://localhost:"+port+"/officer/dashboard");
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("h1"),"Access denied"));
            capture(browser,"09-forbidden");
            browser.get("http://localhost:"+port+"/passenger/dashboard");
            logout(browser,wait);
            login(browser,wait,"officer","Officer@123");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("alert-feed")));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("alert-feed"),"OVERDUE"));
            browser.executeScript("arguments[0].scrollIntoView({block:'center'})",browser.findElement(By.id("alert-feed")));
            capture(browser,"08-alert-view");
            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Review permit"))).click();
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".badge"),"PENDING"));
            capture(browser,"06-officer-review");
            wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[name=approve][value=true]"))).click();
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".badge"),"APPROVED"));
            assertTrue(browser.findElement(By.cssSelector(".badge")).getText().contains("APPROVED"));
            browser.findElement(By.xpath("//button[text()='Activate trip']")).click();
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".badge"),"ACTIVE"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("[data-gps]"),"21.6200"));
            capture(browser,"07-active-trip");
        } finally {
            browser.quit();
        }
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
