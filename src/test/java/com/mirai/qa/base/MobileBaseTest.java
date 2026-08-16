package com.mirai.qa.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.JavascriptExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MobileBaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected AndroidDriver driver;
    private AppiumDriverLocalService service;

    protected static final String BASE_URL = EnvConfig.get("BASE_URL");
    private static final String DEVICE_NAME = EnvConfig.get("ANDROID_DEVICE_NAME");
    private static final String PLATFORM_VERSION = EnvConfig.get("ANDROID_PLATFORM_VERSION");
    private static final String UC_STRING = "N4IgbgpgTgzglgewHYgFwEYA0ICucBq08yaIALAHToDMFADCNgMbIAuUCANp9AJIAmpAJxMyAVjLoxAM2roAbOnRChAQyYKA7JoBMZTZOp1Nx/ifSqAHELEQ6TS/IBGl8Tsv9q1aen1N+ZDr8EE6MIJyqSADmOKpREKTSUGEwEKyscNFooKwAngAOCaggAOIAIgAKAEphcILFANZQvPhkAFbU+QDu+AgA8gCKABJhkLCIKMU69FToIAC+2Dj5/KqsEPwAgqxo6JqOltZkdEKWOli4K2sbAEK5pMibTEwQ+ayb3ADK0GBwLzBhJhQCDXLY7DD7eSHITUIT6MQ6bDAgCOeGB9Wkqk4qWwMFYaxwAOKmwAMiSAPqbADCVIAohUACq0sphPKFUi0gAaFRJvCpvAZYQAFqoYELSGRPCCdDpNN49PImKpqJppJomGJVmJLNJnhA9krVZoIDppGRYWQhHR9Q4dE5zWR5FYmEJ5Px5JIUj8/hABESANoAXWwUXyTE+cCiSCxaEx2Ig2Ey6yg6gyJGKhOgCyAA===";

    @BeforeEach
    void setUp() {
        log.debug("Starting Appium service");
        service = new AppiumServiceBuilder().usingAnyFreePort().build();
        service.start();

        UiAutomator2Options caps = new UiAutomator2Options()
                .setDeviceName(DEVICE_NAME)
                .setPlatformVersion(PLATFORM_VERSION)
                .withBrowserName("Chrome");

        log.debug("Launching AndroidDriver on {}", service.getUrl());
        driver = new AndroidDriver(service.getUrl(), caps);
        driver.get(BASE_URL);
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.setItem('ucString', '" + UC_STRING + "');");
        driver.navigate().refresh();
        log.debug("Mobile browser ready at {}", BASE_URL);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
        if (service != null && service.isRunning()) service.stop();
        log.debug("Appium session closed");
    }
}
