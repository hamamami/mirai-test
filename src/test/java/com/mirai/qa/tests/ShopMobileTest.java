package com.mirai.qa.tests;

import com.mirai.qa.base.EnvConfig;
import com.mirai.qa.base.MobileBaseTest;
import com.mirai.qa.pages.mobile.MobileHomePage;
import com.mirai.qa.pages.mobile.MobileShopPage;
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
@Order(4)
@Epic("Mobile")
@Story("Shop")
@DisplayName("Mobile — Shop")
public class ShopMobileTest extends MobileBaseTest {

    private static final String TEMP_MAIL_INBOX = EnvConfig.get("TEMP_MAIL_INBOX");
    private static final String TEMP_MAIL_PASSWORD = EnvConfig.get("TEMP_MAIL_PASSWORD");

    @Test
    @DisplayName("Visitor can buy an item from the shop on mobile")
    void buyItemsFromShop() throws Exception {
        MailTmClient mail = openTempMailbox();
        MobileHomePage homePage = new MobileHomePage(driver);
        homePage.loginWithEmail(TEMP_MAIL_INBOX, mail);

        homePage.goToSubMenuByLabel("Shop");
        MobileShopPage shopPage = new MobileShopPage(driver);
        shopPage.selectItemByName("gem_pack6");
        shopPage.buyItem();
        assertTrue(shopPage.isPaymentModalVisible(), "Payment modal should be visible");
    }

    @Step("Given a temporary mailbox is ready")
    private MailTmClient openTempMailbox() throws Exception {
        return new MailTmClient(TEMP_MAIL_INBOX, TEMP_MAIL_PASSWORD);
    }
}
