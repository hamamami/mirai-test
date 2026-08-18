package com.mirai.qa.pages.web;

import com.microsoft.playwright.Frame;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.mirai.qa.pages.Selectors;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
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
        attachPaymentWidgetDiagnostics();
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

    @Step("Attach payment widget diagnostics for debugging")
    private void attachPaymentWidgetDiagnostics() {
        Allure.addAttachment("Page screenshot at failure", "image/png",
            new ByteArrayInputStream(page.screenshot()), "png");

        String allFrameUrls = page.frames().stream()
            .map(Frame::url)
            .collect(Collectors.joining("\n"));
        Allure.addAttachment("All frames at failure", "text/plain", allFrameUrls);

        List<Frame> relevantFrames = page.frames().stream()
            .filter(f -> Arrays.stream(Selectors.PAYMENT_FRAME_MARKERS)
                .anyMatch(marker -> f.url().contains(marker) || f.name().contains(marker)))
            .collect(Collectors.toList());

        if (relevantFrames.isEmpty()) {
            Allure.addAttachment("Payment widget frame not found", "text/plain",
                "No frame matched any of: " + String.join(", ", Selectors.PAYMENT_FRAME_MARKERS)
                    + ". See 'All frames at failure' above.");
            return;
        }

        for (Frame frame : relevantFrames) {
            String label = frame.url().length() > 80 ? frame.url().substring(0, 80) + "..." : frame.url();
            try {
                Allure.addAttachment("Frame HTML: " + label, "text/html", frame.content());
            } catch (PlaywrightException e) {
                Allure.addAttachment("Frame HTML: " + label, "text/plain",
                    "Could not read content: " + e.getMessage());
            }
            Allure.addAttachment("Selector candidates: " + label, "text/plain",
                testSelectorCandidates(frame));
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
