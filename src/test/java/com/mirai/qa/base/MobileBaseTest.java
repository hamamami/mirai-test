package com.mirai.qa.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public class MobileBaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected AndroidDriver driver;
    private AppiumDriverLocalService service;

    protected static final String BASE_URL = EnvConfig.get("BASE_URL");
    private static final String DEVICE_NAME = EnvConfig.get("ANDROID_DEVICE_NAME");
    private static final String PLATFORM_VERSION = EnvConfig.get("ANDROID_PLATFORM_VERSION");

    @BeforeEach
    void setUp() {
        log.debug("Starting Appium service");
        service = new AppiumServiceBuilder()
                .usingAnyFreePort()
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "uiautomator2:chromedriver_autodownload")
                .build();
        service.start();

        UiAutomator2Options caps = new UiAutomator2Options()
                .setDeviceName(DEVICE_NAME)
                .setPlatformVersion(PLATFORM_VERSION)
                .withBrowserName("Chrome")
                .setChromeOptions(Map.of("args", List.of("--lang=en-US")));

        log.debug("Launching AndroidDriver on {}", service.getUrl());
        driver = new AndroidDriver(service.getUrl(), caps);
        driver.get(BASE_URL);
        dismissCookieConsent();
        log.debug("Mobile browser ready at {}", BASE_URL);
    }

    /**
     * The Usercentrics CMP banner renders inside a shadow root
     * (#usercentrics-cmp-ui), so plain By.cssSelector/By.xpath can't reach it.
     * Unlike Playwright's addInitScript on web, Selenium/Appium has no way to
     * pre-seed consent before the CMP script runs, so the banner is real here
     * and has to be dismissed by clicking through the shadow DOM via JS.
     */
    private void dismissCookieConsent() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String acceptButtonPresent =
                "var h = document.getElementById('usercentrics-cmp-ui');" +
                "return !!(h && h.shadowRoot && h.shadowRoot.getElementById('accept'));";
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> (Boolean) js.executeScript(acceptButtonPresent));
            js.executeScript(
                    "document.getElementById('usercentrics-cmp-ui').shadowRoot.getElementById('accept').click();");
            log.debug("Cookie consent banner dismissed");
        } catch (TimeoutException e) {
            log.warn("Cookie consent banner did not appear within timeout — continuing anyway");
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
        if (service != null && service.isRunning()) service.stop();
        log.debug("Appium session closed");
    }
}
