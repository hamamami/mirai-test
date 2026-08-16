package com.mirai.qa.tests;

import com.microsoft.playwright.Browser;
import com.mirai.qa.base.BaseTest;
import com.mirai.qa.pages.web.HomePage;
import com.mirai.qa.pages.web.ShopPage;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Order(3)
public class ShopTest extends BaseTest {

    @Override
    protected Browser.NewContextOptions contextOptions() {
        return new Browser.NewContextOptions()
                .setViewportSize(1280, 800)
                .setStorageStatePath(Paths.get("target/auth.json"));
    }

    @Test
    void buyItemsFromShop() {
        log.debug("Buying items from shop");
        HomePage homePage = new HomePage(page);
        homePage.goToSubMenuByLabel("Shop");
        ShopPage shopPage = new ShopPage(page);
        shopPage.selectItemByName("Brexton");
        shopPage.buyItem();
        assertTrue(shopPage.isPaymentModalVisible(), "Payment modal should be visible");
    }
}
