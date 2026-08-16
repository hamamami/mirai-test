package com.mirai.qa.tests;

import com.mirai.qa.base.BaseTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SmokeTest extends BaseTest {

    @Test
    void shouldLandOnStumbleGuysHomepage() {
        assertTrue(page.url().startsWith(BASE_URL),
            "Expected " + BASE_URL + " but got: " + page.url());
    }
}
