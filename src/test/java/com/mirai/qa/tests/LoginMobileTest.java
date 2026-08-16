package com.mirai.qa.tests;

import com.mirai.qa.base.EnvConfig;
import com.mirai.qa.base.MobileBaseTest;
import com.mirai.qa.pages.mobile.MobileHomePage;
import com.mirai.qa.utils.MailinatorClient;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mobile")
@Order(2)
public class LoginMobileTest extends MobileBaseTest {

    private static final String MAILINATOR_INBOX = EnvConfig.get("TEMP_MAIL_INBOX");
    private static final String MAILINATOR_PASSWORD = EnvConfig.get("TEMP_MAIL_PASSWORD");
    private static final String TEMP_USERNAME = EnvConfig.get("TEMP_USERNAME");

    @Test
    void loginWithEmail() throws Exception {
        MailinatorClient mail = new MailinatorClient(MAILINATOR_INBOX, MAILINATOR_PASSWORD);
        MobileHomePage homePage = new MobileHomePage(driver);
        homePage.loginWithEmail(MAILINATOR_INBOX, mail);

        String loggedUser = homePage.getLoggedUser().trim();
        assertTrue(loggedUser.contains(TEMP_USERNAME),
                "Expected '" + loggedUser + "' to contain '" + TEMP_USERNAME + "'");
    }
}
