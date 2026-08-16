package com.mirai.qa.pages.mobile;

import com.mirai.qa.pages.Selectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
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

    public void selectItemByName(String personaName) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(Selectors.itemImage(personaName)))).click();
    }

    public void buyItem() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(Selectors.BUY_BUTTON))).click();
    }

    public boolean isPaymentModalVisible() {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(Selectors.PAYMENT_IFRAME)));
        return true;
    }
}
