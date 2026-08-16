package com.mirai.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class HomePage {

    private final Page page;

    private final Locator visitorSetting;
    private final Locator connexionButton;

    public HomePage(Page page) {
        this.page = page;
        this.visitorSetting = page.locator(".mt-5").first();
        this.connexionButton = page.locator(".space-y-5");
    }

    public void clickOnVisitorSetting() {
        visitorSetting.click();
    }

    public void clickOnConnexionButton() {
        connexionButton.click();
    }
}
