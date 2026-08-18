package com.mirai.qa.tests;

import com.mirai.qa.base.EnvConfig;
import com.mirai.qa.base.MobileBaseTest;
import com.mirai.qa.pages.mobile.MobileHomePage;
import com.mirai.qa.utils.MailTmClient;
import io.qameta.allure.Epic;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mobile")
@Order(2)
@Epic("Mobile")
@Story("Login")
@DisplayName("Mobile — Login")
public class LoginMobileTest extends MobileBaseTest {

    private static final String TEMP_MAIL_INBOX = EnvConfig.get("TEMP_MAIL_INBOX");
    private static final String TEMP_MAIL_PASSWORD = EnvConfig.get("TEMP_MAIL_PASSWORD");
    private static final String TEMP_USERNAME = EnvConfig.get("TEMP_USERNAME");

    @Test
    @DisplayName("Visitor can log in with a one-time email code on mobile")
    void loginWithEmail() throws Exception {
        MailTmClient mail = openTempMailbox();
        MobileHomePage homePage = new MobileHomePage(driver);
        homePage.loginWithEmail(TEMP_MAIL_INBOX, mail);

        String loggedUser = homePage.getLoggedUser().trim();
        assertLoggedUserIs(loggedUser, TEMP_USERNAME);
    }

    @Step("Given a temporary mailbox is ready")
    private MailTmClient openTempMailbox() throws Exception {
        return new MailTmClient(TEMP_MAIL_INBOX, TEMP_MAIL_PASSWORD);
    }

    @Step("Then the logged-in user should be '{expectedUsername}'")
    private void assertLoggedUserIs(String actualUser, String expectedUsername) {
        assertTrue(actualUser.toLowerCase().contains(expectedUsername.toLowerCase()),
                "Expected '" + actualUser + "' to contain '" + expectedUsername + "'");
    }
}
