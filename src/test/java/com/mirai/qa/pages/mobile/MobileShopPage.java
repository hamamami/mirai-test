package com.mirai.qa.pages.mobile;

import com.mirai.qa.pages.Selectors;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.ByteArrayInputStream;
import java.time.Duration;

public class MobileShopPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MobileShopPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @Step("When the visitor selects the '{personaName}' item in the shop")
    public void selectItemByName(String personaName) {
        clickWhenClickable(By.cssSelector(Selectors.itemImage(personaName)));
    }

    @Step("And clicks Buy")
    public void buyItem() {
        clickWhenClickable(By.cssSelector(Selectors.BUY_BUTTON));
    }

    private void clickWhenClickable(By locator) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    @Step("Then the payment modal should be visible")
    public boolean isPaymentModalVisible() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(Selectors.PAYMENT_IFRAME)));
            driver.switchTo().frame(driver.findElement(By.cssSelector(Selectors.PAYMENT_IFRAME)));
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(Selectors.PAYMENT_WIDGET_IFRAME)));
            driver.switchTo().frame(driver.findElement(By.cssSelector(Selectors.PAYMENT_WIDGET_IFRAME)));
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector(Selectors.CARD_NUMBER_INPUT))) != null;
        } catch (TimeoutException e) {
            attachPaymentWidgetDiagnostics();
            throw e;
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    @Step("Attach payment widget diagnostics for debugging")
    private void attachPaymentWidgetDiagnostics() {
        Allure.addAttachment("Page screenshot at failure", "image/png",
            new ByteArrayInputStream(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)), "png");
        Allure.addAttachment("Frame HTML at failure", "text/html", driver.getPageSource());
        Allure.addAttachment("Card number selector candidates", "text/plain",
            testSelectorCandidates());
    }

    @Step("Test candidate selectors against the current frame context")
    private String testSelectorCandidates() {
        StringBuilder report = new StringBuilder();
        for (String selector : Selectors.CARD_NUMBER_INPUT_CANDIDATES) {
            int count;
            try {
                count = driver.findElements(By.cssSelector(selector)).size();
            } catch (Exception e) {
                count = -1;
            }
            report.append(String.format("%-45s -> %d match(es)%n", selector, count));
        }
        return report.toString();
    }
}
