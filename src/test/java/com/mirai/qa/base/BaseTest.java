package com.mirai.qa.base;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test-id");
        browser = playwright.chromium().launch(
            new BrowserType.LaunchOptions().setHeadless(false)
        );
        context = browser.newContext(contextOptions());
        context.addInitScript("localStorage.setItem('ucString', 'N4IgbgpgTgzglgewHYgFwEYA0ICucBq08yaIALAHToDMFADCNgMbIAuUCANp9AJIAmpAJxMyAVjLoxAM2roAbOnRChAQyYKA7JoBMZTZOp1Nx/ifSqAHELEQ6TS/IBGl8Tsv9q1aen1N+ZDr8EE6MIJyqSADmOKpREKTSUGEwEKyscNFooKwAngAOCaggAOIAIgAKAEphcILFANZQvPhkAFbU+QDu+AgA8gCKABJhkLCIKMU69FToIAC+2Dj5/KqsEPwAgqxo6JqOltZkdEKWOli4K2sbAEK5pMibTEwQ+ayb3ADK0GBwLzBhJhQCDXLY7DD7eSHITUIT6MQ6bDAgCOeGB9Wkqk4qWwMFYaxwAOKmwAMiSAPqbADCVIAohUACq0sphPKFUi0gAaFRJvCpvAZYQAFqoYELSGRPCCdDpNN49PImKpqJppJomGJVmJLNJnhA9krVZoIDppGRYWQhHR9Q4dE5zWR5FYmEJ5Px5JIUj8/hABESANoAXWwUXyTE+cCiSCxaEx2Ig2Ey6yg6gyJGKhOgCyAA===');");
        page = context.newPage();
        page.navigate(BASE_URL);
        log.debug("Navigated to {}", BASE_URL);
    }

    protected Browser.NewContextOptions contextOptions() {
        return new Browser.NewContextOptions()
                .setViewportSize(1280, 800)
                .setLocale("en-US");
    }

    @AfterEach
    void tearDown() {
        log.debug("Tearing down browser context");
        page.close();
        context.close();
        browser.close();
        playwright.close();
    }
}
