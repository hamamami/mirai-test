package com.mirai.qa.tests;

import com.mirai.qa.base.EnvConfig;
import com.mirai.qa.base.MobileBaseTest;
import com.mirai.qa.pages.mobile.MobileHomePage;
import com.mirai.qa.pages.mobile.MobileShopPage;
import com.mirai.qa.utils.MailinatorClient;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mobile")
@Order(4)
public class ShopMobileTest extends MobileBaseTest {

    private static final String MAILINATOR_INBOX = EnvConfig.get("TEMP_MAIL_INBOX");
    private static final String MAILINATOR_PASSWORD = EnvConfig.get("TEMP_MAIL_PASSWORD");

    @Test
    void buyItemsFromShop() throws Exception {
        MailinatorClient mail = new MailinatorClient(MAILINATOR_INBOX, MAILINATOR_PASSWORD);
        MobileHomePage homePage = new MobileHomePage(driver);
        homePage.loginWithEmail(MAILINATOR_INBOX, mail);

        homePage.goToSubMenuByLabel("Shop");
        MobileShopPage shopPage = new MobileShopPage(driver);
        shopPage.selectItemByName("Brexton");
        shopPage.buyItem();
        assertTrue(shopPage.isPaymentModalVisible(), "Payment modal should be visible");
    }
}
