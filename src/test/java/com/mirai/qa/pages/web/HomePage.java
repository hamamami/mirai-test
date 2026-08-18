package com.mirai.qa.pages.web;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.mirai.qa.pages.Selectors;
import com.mirai.qa.utils.MailTmClient;
import io.qameta.allure.Step;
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

    @Step("Log in with email {email}")
    public void loginWithEmail(String email, MailTmClient mail) throws Exception {
        log.debug("Starting email login flow for {}", email);
        openEmailLoginFlow();
        submitEmail(email);
        MailTmClient.Email otpEmail = waitForOtpEmail(mail);
        String otp = extractOtp(otpEmail);
        enterOtpAndSubmit(otp);
        log.debug("Login complete");
    }

    @Step("Given the visitor opens the email login flow")
    private void openEmailLoginFlow() {
        visitorSetting.click();
        connexionButton.click();
        byEmailButton.click();
    }

    @Step("When the visitor submits their email address {email}")
    private void submitEmail(String email) {
        emailInput.fill(email);
        emailConfirmationButton.click();
    }

    @Step("And waits for the OTP email to arrive")
    private MailTmClient.Email waitForOtpEmail(MailTmClient mail) throws Exception {
        MailTmClient.Email otpEmail = mail.waitForEmail("Your Scopely Account one-time code");
        if (otpEmail == null) throw new RuntimeException("No OTP email received within 60 seconds");
        return otpEmail;
    }

    @Step("And extracts the OTP code from the email")
    private String extractOtp(MailTmClient.Email otpEmail) {
        String otp = MailTmClient.extractOtp(otpEmail.content());
        if (otp == null) throw new RuntimeException("Could not extract OTP from email content");
        log.debug("OTP extracted: {}", otp);
        return otp;
    }

    @Step("Then the visitor enters the OTP and completes login")
    private void enterOtpAndSubmit(String otp) {
        for (int i = 0; i < otp.length(); i++) {
            page.locator(Selectors.otpInput(i)).fill(String.valueOf(otp.charAt(i)));
        }
        confirmOTP.click();
        page.waitForLoadState();
    }

    @Step("Read the currently logged-in user")
    public String getLoggedUser() {
        visitorSetting.hover();
        return loggedUser.textContent();
    }

    @Step("When the visitor navigates to the '{label}' section")
    public void goToSubMenuByLabel(String label) {
        subMenu.locator("li").filter(new Locator.FilterOptions().setHasText(label)).click();
        page.waitForLoadState();
    }
}
