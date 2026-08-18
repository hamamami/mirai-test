package com.mirai.qa.pages.web;

import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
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
        FrameLocator paymentFrame = page.frameLocator(Selectors.PAYMENT_IFRAME)
            .frameLocator(Selectors.PAYMENT_WIDGET_IFRAME);
        Locator cardNumberInput = paymentFrame.locator(Selectors.CARD_NUMBER_INPUT);
        cardNumberInput.waitFor(new Locator.WaitForOptions()
            .setState(WaitForSelectorState.VISIBLE)
            .setTimeout(60_000));
        return cardNumberInput.isVisible();
    }
}
