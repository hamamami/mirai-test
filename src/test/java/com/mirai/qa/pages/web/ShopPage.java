package com.mirai.qa.pages.web;

import com.microsoft.playwright.Frame;
import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.mirai.qa.pages.Selectors;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;

import java.io.ByteArrayInputStream;
import java.util.stream.Collectors;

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
        try {
            cardNumberInput.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(60_000));
        } catch (PlaywrightException e) {
            attachPaymentWidgetDiagnostics();
            throw e;
        }
        return cardNumberInput.isVisible();
    }

    @Step("Attach payment widget diagnostics for debugging")
    private void attachPaymentWidgetDiagnostics() {
        Allure.addAttachment("Page screenshot at failure", "image/png",
            new ByteArrayInputStream(page.screenshot()), "png");

        Frame widgetFrame = page.frames().stream()
            .filter(f -> f.url().contains("xpaystation") || f.name().contains("xpaystation"))
            .reduce((first, last) -> last)
            .orElse(null);

        if (widgetFrame != null) {
            Allure.addAttachment("Payment widget iframe URL", "text/plain", widgetFrame.url());
            Allure.addAttachment("Payment widget iframe HTML", "text/html", widgetFrame.content());
            Allure.addAttachment("Card number selector candidates", "text/plain",
                testSelectorCandidates(widgetFrame));
        } else {
            String allFrameUrls = page.frames().stream()
                .map(Frame::url)
                .collect(Collectors.joining("\n"));
            Allure.addAttachment("Payment widget iframe not found", "text/plain",
                "No frame matching 'xpaystation' found. All frame URLs:\n" + allFrameUrls);
        }
    }

    @Step("Test candidate selectors against the payment widget frame")
    private String testSelectorCandidates(Frame widgetFrame) {
        StringBuilder report = new StringBuilder();
        for (String selector : Selectors.CARD_NUMBER_INPUT_CANDIDATES) {
            int count;
            try {
                count = widgetFrame.locator(selector).count();
            } catch (PlaywrightException e) {
                count = -1;
            }
            report.append(String.format("%-45s -> %d match(es)%n", selector, count));
        }
        return report.toString();
    }
}
