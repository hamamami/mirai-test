package com.mirai.qa.pages.mobile;

import com.mirai.qa.pages.Selectors;
import com.mirai.qa.utils.MailinatorClient;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class MobileHomePage {

    private static final Logger log = LoggerFactory.getLogger(MobileHomePage.class);

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MobileHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void loginWithEmail(String email, MailinatorClient mail) throws Exception {
        log.debug("Starting mobile email login for {}", email);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(Selectors.VISITOR_SETTING))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(Selectors.CONNEXION_BUTTON))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(Selectors.BY_EMAIL_BUTTON))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.tagName("input"))).sendKeys(email);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(Selectors.EMAIL_SUBMIT))).click();
        log.debug("Email submitted, waiting for OTP");

        MailinatorClient.Email otpEmail = mail.waitForEmail("Your Scopely Account one-time code");
        if (otpEmail == null) throw new RuntimeException("No OTP email received within 60 seconds");

        String otp = MailinatorClient.extractOtp(otpEmail.content());
        if (otp == null) throw new RuntimeException("Could not extract OTP from email content");
        log.debug("OTP extracted: {}", otp);

        for (int i = 0; i < otp.length(); i++) {
            driver.findElement(By.cssSelector(Selectors.otpInput(i)))
                    .sendKeys(String.valueOf(otp.charAt(i)));
        }
        wait.until(ExpectedConditions.elementToBeClickable(By.tagName("button"))).click();
        log.debug("Mobile login complete");
    }

    public String getLoggedUser() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(Selectors.VISITOR_SETTING))).click();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(Selectors.LOGGED_USER))).getText();
    }

    public void goToSubMenuByLabel(String label) {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(Selectors.VISITOR_SETTING))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(Selectors.SUB_MENU_ITEMS)));
        driver.findElements(By.cssSelector(Selectors.SUB_MENU_ITEMS)).stream()
                .filter(el -> el.getText().trim().equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sub-menu item not found: " + label))
                .click();
    }
}
