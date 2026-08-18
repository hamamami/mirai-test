package com.mirai.qa.base;

import com.microsoft.playwright.*;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    protected static final String BASE_URL = EnvConfig.get("BASE_URL");

    @BeforeEach
    void setUp() {
        log.debug("Setting up browser context for {}", getClass().getSimpleName());
        launchBrowser();
        openHomePage(BASE_URL);
    }

    @Step("Given a browser is launched with a fresh")
    private void launchBrowser() {
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test-id");
        browser = playwright.chromium().launch(
            new BrowserType.LaunchOptions().setHeadless(isHeadless())
        );
        context = browser.newContext(contextOptions());
        context.addInitScript("localStorage.setItem('ucString', 'N4IgbgpgTgzglgewHYgFwEYA0ICucBq08yaIALAHToDMFADCNgMbIAuUCANp9AJIAmpAJxMyAVjLoxAM2roAbOnRChAQyYKA7JoBMZTZOp1Nx/ifSqAHELEQ6TS/IBGl8Tsv9q1aen1N+ZDr8EE6MIJyqSADmOKpREKTSUGEwEKyscNFooKwAngAOCaggAOIAIgAKAEphcILFANZQvPhkAFbU+QDu+AgA8gCKABJhkLCIKMU69FToIAC+2Dj5/KqsEPwAgqxo6JqOltZkdEKWOli4K2sbAEK5pMibTEwQ+ayb3ADK0GBwLzBhJhQCDXLY7DD7eSHITUIT6MQ6bDAgCOeGB9Wkqk4qWwMFYaxwAOKmwAMiSAPqbADCVIAohUACq0sphPKFUi0gAaFRJvCpvAZYQAFqoYELSGRPCCdDpNN49PImKpqJppJomGJVmJLNJnhA9krVZoIDppGRYWQhHR9Q4dE5zWR5FYmEJ5Px5JIUj8/hABESANoAXWwUXyTE+cCiSCxaEx2Ig2Ey6yg6gyJGKhOgCyAA===');");
        page = context.newPage();
    }

    @Step("And the visitor navigates to {url}")
    private void openHomePage(String url) {
        page.navigate(url);
        log.debug("Navigated to {}", url);
    }

    private static boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }

    protected Browser.NewContextOptions contextOptions() {
        return new Browser.NewContextOptions()
                .setViewportSize(1280, 800)
                .setLocale("en-US")
                .setRecordVideoDir(Paths.get("target/videos"))
                .setRecordVideoSize(1280, 800);
    }

    @AfterEach
    void tearDown() {
        log.debug("Tearing down browser context");
        // Artificial delay: Playwright execution outruns the UI, so recordings can miss last steps
        // This is made for the assessment purpose. No wait is really needed for the test to pass.
        page.waitForTimeout(3000);
        page.close();
        attachScreenRecording();
        context.close();
        browser.close();
        playwright.close();
    }

    @Step("Attach the screen recording to the Allure report")
    private void attachScreenRecording() {
        Video video = page.video();
        if (video == null) return;
        try {
            Allure.addAttachment("Screen recording", "video/webm",
                    Files.newInputStream(video.path()), "webm");
        } catch (IOException e) {
            log.warn("Could not attach screen recording", e);
        }
    }
}
