package com.mirai.qa.pages.web;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.mirai.qa.pages.Selectors;
import io.qameta.allure.Step;

public class ShopPage {

    private final Page page;
    private final Locator uniqueItemButton;

    public ShopPage(Page page) {
        this.page = page;
        this.uniqueItemButton = page.locator(Selectors.BUY_BUTTON);
    }

    @Step("When the visitor selects the '{personaName}' item in the shop")
    public void selectItemByName(String personaName) {
        page.locator(Selectors.itemImage(personaName)).click();
        page.waitForLoadState();
    }

    @Step("And clicks Buy")
    public void buyItem() {
        uniqueItemButton.click();
    }

    @Step("Then the payment modal should be visible")
    public boolean isPaymentModalVisible() {
        page.waitForFunction(
            "document.querySelectorAll('" + Selectors.PAYMENT_IFRAME + "').length > 0",
            null,
            new Page.WaitForFunctionOptions().setTimeout(30_000)
        );
        return (Boolean) page.evaluate(
            "document.querySelectorAll('" + Selectors.PAYMENT_IFRAME + "').length > 0"
        );
    }
}
