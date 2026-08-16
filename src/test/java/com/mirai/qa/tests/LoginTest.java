package com.mirai.qa.tests;

import com.microsoft.playwright.BrowserContext;
import com.mirai.qa.base.BaseTest;
import com.mirai.qa.base.EnvConfig;
import com.mirai.qa.pages.web.HomePage;
import com.mirai.qa.utils.MailinatorClient;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Order(1)
public class LoginTest extends BaseTest {

    private static final String MAILINATOR_INBOX = EnvConfig.get("TEMP_MAIL_INBOX");
    private static final String MAILINATOR_PASSWORD = EnvConfig.get("TEMP_MAIL_PASSWORD");
    private static final String TEMP_USERNAME = EnvConfig.get("TEMP_USERNAME");

    @Test
    void loginWithEmail() throws Exception {
        MailinatorClient mail = new MailinatorClient(MAILINATOR_INBOX, MAILINATOR_PASSWORD);
        HomePage homePage = new HomePage(page);
        homePage.loginWithEmail(MAILINATOR_INBOX, mail);

        String loggedUser = homePage.getLoggedUser().trim();
        assertTrue(loggedUser.contains(TEMP_USERNAME), "Expected " + loggedUser + " to contain " + TEMP_USERNAME);

        context.storageState(new BrowserContext.StorageStateOptions().setPath(Paths.get("target/auth.json")));
        log.debug("Auth state saved to target/auth.json");
    }
}
