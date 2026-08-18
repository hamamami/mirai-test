package com.mirai.qa.pages.web;

import com.microsoft.playwright.Frame;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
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
        long deadline = System.currentTimeMillis() + 60_000;
        PlaywrightException lastError = null;
        while (System.currentTimeMillis() < deadline) {
            long remaining = Math.max(1_000, deadline - System.currentTimeMillis());
            try {
                Frame cardFrame = waitForFrame(Selectors.CARD_FRAME_MARKER, remaining);
                Locator cardNumberInput = cardFrame.locator(Selectors.CARD_NUMBER_INPUT);
                cardNumberInput.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(remaining));
                return cardNumberInput.isVisible();
            } catch (PlaywrightException e) {
                lastError = e;
                page.waitForTimeout(250);
            }
        }
        throw lastError != null
            ? lastError
            : new PlaywrightException("Payment modal card input never became visible within 60000ms");
    }

    private Frame waitForFrame(String urlMarker, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        do {
            for (Frame frame : page.frames()) {
                if (frame.url().contains(urlMarker)) {
                    return frame;
                }
            }
            page.waitForTimeout(250);
        } while (System.currentTimeMillis() < deadline);
        throw new PlaywrightException("No frame matching '" + urlMarker + "' attached within " + timeoutMs + "ms");
    }
}
