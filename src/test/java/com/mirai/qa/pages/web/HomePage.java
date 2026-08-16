package com.mirai.qa.pages.web;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.mirai.qa.pages.Selectors;
import com.mirai.qa.utils.MailinatorClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HomePage {

    private static final Logger log = LoggerFactory.getLogger(HomePage.class);

    private final Page page;

    private final Locator visitorSetting;
    private final Locator connexionButton;
    private final Locator byEmailButton;
    private final Locator emailInput;
    private final Locator emailConfirmationButton;
    private final Locator confirmOTP;
    private final Locator loggedUser;
    private final Locator subMenu;

    public HomePage(Page page) {
        this.page = page;
        this.visitorSetting = page.locator(Selectors.VISITOR_SETTING).first();
        this.connexionButton = page.locator(Selectors.CONNEXION_BUTTON).first();
        this.byEmailButton = page.locator(Selectors.BY_EMAIL_BUTTON).first();
        this.emailInput = page.locator("input");
        this.emailConfirmationButton = page.getByTestId("site-email-input-submit-button");
        this.confirmOTP = page.locator("button");
        this.loggedUser = page.locator(Selectors.LOGGED_USER);
        this.subMenu = page.locator(Selectors.SUB_MENU);
    }

    public void loginWithEmail(String email, MailinatorClient mail) throws Exception {
        log.debug("Starting email login flow for {}", email);
        visitorSetting.click();
        connexionButton.click();
        byEmailButton.click();
        emailInput.fill(email);
        emailConfirmationButton.click();
        log.debug("Email submitted, waiting for OTP");

        MailinatorClient.Email otpEmail = mail.waitForEmail("Your Scopely Account one-time code");
        if (otpEmail == null) throw new RuntimeException("No OTP email received within 60 seconds");

        String otp = MailinatorClient.extractOtp(otpEmail.content());
        if (otp == null) throw new RuntimeException("Could not extract OTP from email content");
        log.debug("OTP extracted: {}", otp);

        for (int i = 0; i < otp.length(); i++) {
            page.locator(Selectors.otpInput(i)).fill(String.valueOf(otp.charAt(i)));
        }
        confirmOTP.click();
        page.waitForLoadState();
        log.debug("Login complete");
    }

    public String getLoggedUser() {
        visitorSetting.hover();
        return loggedUser.textContent();
    }

    public void goToSubMenuByLabel(String label) {
        subMenu.locator("li").filter(new Locator.FilterOptions().setHasText(label)).click();
        page.waitForLoadState();
    }
}
