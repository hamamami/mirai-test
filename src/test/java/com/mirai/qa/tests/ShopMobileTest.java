package com.mirai.qa.tests;

import com.mirai.qa.base.EnvConfig;
import com.mirai.qa.base.MobileBaseTest;
import com.mirai.qa.pages.mobile.MobileHomePage;
import com.mirai.qa.pages.mobile.MobileShopPage;
import com.mirai.qa.utils.MailTmClient;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mobile")
@Order(4)
public class ShopMobileTest extends MobileBaseTest {

    private static final String TEMP_MAIL_INBOX = EnvConfig.get("TEMP_MAIL_INBOX");
    private static final String TEMP_MAIL_PASSWORD = EnvConfig.get("TEMP_MAIL_PASSWORD");

    @Test
    void buyItemsFromShop() throws Exception {
        MailTmClient mail = new MailTmClient(TEMP_MAIL_INBOX, TEMP_MAIL_PASSWORD);
        MobileHomePage homePage = new MobileHomePage(driver);
        homePage.loginWithEmail(TEMP_MAIL_INBOX, mail);

        homePage.goToSubMenuByLabel("Shop");
        MobileShopPage shopPage = new MobileShopPage(driver);
        shopPage.selectItemByName("gem_pack6");
        shopPage.buyItem();
        assertTrue(shopPage.isPaymentModalVisible(), "Payment modal should be visible");
    }
}
