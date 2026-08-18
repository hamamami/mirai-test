package com.mirai.qa.pages.mobile;

import com.mirai.qa.pages.Selectors;
import com.mirai.qa.utils.MailTmClient;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

public class MobileHomePage {

    private static final Logger log = LoggerFactory.getLogger(MobileHomePage.class);

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MobileHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void loginWithEmail(String email, MailTmClient mail) throws Exception {
        log.debug("Starting mobile email login for {}", email);
        waitForLastClickable(Selectors.VISITOR_SETTING).click();
        waitForLastClickable(Selectors.CONNEXION_BUTTON).click();
        waitForLastClickable(Selectors.BY_EMAIL_BUTTON).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.tagName("input"))).sendKeys(email);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(Selectors.EMAIL_SUBMIT))).click();
        log.debug("Email submitted, waiting for OTP");

        MailTmClient.Email otpEmail = mail.waitForEmail("Your Scopely Account one-time code");
        if (otpEmail == null) throw new RuntimeException("No OTP email received within 60 seconds");

        String otp = MailTmClient.extractOtp(otpEmail.content());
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
        waitForLastClickable(Selectors.VISITOR_SETTING).click();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(Selectors.MOBILE_LOGGED_USER))).getText();
    }

    public void goToSubMenuByLabel(String label) {
        waitForLastClickable(Selectors.VISITOR_SETTING).click();
        wait.until(d -> d.findElements(By.cssSelector(Selectors.MOBILE_SUB_MENU_ITEMS)).stream()
                .anyMatch(WebElement::isDisplayed));
        driver.findElements(By.cssSelector(Selectors.MOBILE_SUB_MENU_ITEMS)).stream()
                .filter(el -> el.isDisplayed() && el.getText().trim().equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sub-menu item not found: " + label))
                .click();
    }

    /* Wait for the last clickable element in the list, needed for mobile */
    private WebElement waitForLastClickable(String cssSelector) {
        return wait.until(d -> {
            List<WebElement> elements = d.findElements(By.cssSelector(cssSelector));
            if (elements.isEmpty()) return null;
            WebElement last = elements.get(elements.size() - 1);
            return (last.isDisplayed() && last.isEnabled()) ? last : null;
        });
    }
}
