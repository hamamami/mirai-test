package com.mirai.qa.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.Base64;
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
        launchDriver();
        driver.get(BASE_URL);
        dismissCookieConsent();
        startScreenRecording();
        log.debug("Mobile browser ready at {}", BASE_URL);
    }

    @Step("Given the Appium service and Android Chrome driver are started")
    private void launchDriver() {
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
    }

    @Step("And the visitor dismisses the cookie consent banner")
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

    @Step("And screen recording is started")
    private void startScreenRecording() {
        try {
            driver.startRecordingScreen();
        } catch (Exception e) {
            log.warn("Could not start screen recording", e);
        }
    }

    @AfterEach
    void tearDown() {
        attachScreenRecording();
        if (driver != null) driver.quit();
        if (service != null && service.isRunning()) service.stop();
        log.debug("Appium session closed");
    }

    @Step("Attach the screen recording to the Allure report")
    private void attachScreenRecording() {
        if (driver == null) return;
        try {
            String base64Video = driver.stopRecordingScreen();
            if (base64Video == null || base64Video.isEmpty()) return;
            byte[] videoBytes = Base64.getDecoder().decode(base64Video);
            Allure.addAttachment("Screen recording", "video/mp4",
                    new ByteArrayInputStream(videoBytes), "mp4");
        } catch (Exception e) {
            log.warn("Could not attach screen recording", e);
        }
    }
}
