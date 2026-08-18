package com.mirai.qa.tests;

import com.microsoft.playwright.BrowserContext;
import com.mirai.qa.base.BaseTest;
import com.mirai.qa.base.EnvConfig;
import com.mirai.qa.pages.web.HomePage;
import com.mirai.qa.utils.MailTmClient;
import io.qameta.allure.Epic;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Order(1)
@Epic("Web")
@Story("Login")
@DisplayName("Web — Login")
public class LoginTest extends BaseTest {

    private static final String TEMP_MAIL_INBOX = EnvConfig.get("TEMP_MAIL_INBOX");
    private static final String TEMP_MAIL_PASSWORD = EnvConfig.get("TEMP_MAIL_PASSWORD");
    private static final String TEMP_USERNAME = EnvConfig.get("TEMP_USERNAME");

    @Test
    @DisplayName("Visitor can log in with a one-time email code")
    void loginWithEmail() throws Exception {
        MailTmClient mail = openTempMailbox();
        HomePage homePage = new HomePage(page);
        homePage.loginWithEmail(TEMP_MAIL_INBOX, mail);

        String loggedUser = homePage.getLoggedUser().trim();
        assertLoggedUserIs(loggedUser, TEMP_USERNAME);

        saveAuthState();
    }

    @Step("Given a temporary mailbox is ready")
    private MailTmClient openTempMailbox() throws Exception {
        return new MailTmClient(TEMP_MAIL_INBOX, TEMP_MAIL_PASSWORD);
    }

    @Step("Then the logged-in user should be '{expectedUsername}'")
    private void assertLoggedUserIs(String actualUser, String expectedUsername) {
        assertTrue(actualUser.contains(expectedUsername),
                "Expected " + actualUser + " to contain " + expectedUsername);
    }

    @Step("And the authenticated session is saved for reuse by later tests")
    private void saveAuthState() {
        context.storageState(new BrowserContext.StorageStateOptions().setPath(Paths.get("target/auth.json")));
        log.debug("Auth state saved to target/auth.json");
    }
}
