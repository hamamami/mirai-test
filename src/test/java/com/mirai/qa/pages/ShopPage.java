package com.mirai.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ShopPage {

    private final Page page;

    private final Locator uniqueItemButton;
    private static final String PAYMENT_IFRAME = "iframe[allowpaymentrequest]";

    public ShopPage(Page page) {
        this.page = page;
        this.uniqueItemButton = page.locator(".DetailsModal_modal__price_button__lwdUM");
    }

    public void selectItemByName(String personaName) {
        page.locator("img[src*='" + personaName + "']").click();
        page.waitForLoadState();
    }

    public void buyItem() {
        uniqueItemButton.click();
    }

    public boolean isPaymentModalVisible() {
        page.waitForFunction(
            "document.querySelectorAll('" + PAYMENT_IFRAME + "').length > 0",
            null,
            new Page.WaitForFunctionOptions().setTimeout(30_000)
        );
        return (Boolean) page.evaluate(
            "document.querySelectorAll('" + PAYMENT_IFRAME + "').length > 0"
        );
    }
}
