package com.mirai.qa.pages.mobile;

import com.mirai.qa.pages.Selectors;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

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
        } finally {
            driver.switchTo().defaultContent();
        }
    }
}
