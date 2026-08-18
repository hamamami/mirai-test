package com.mirai.qa.tests;

import com.microsoft.playwright.Browser;
import com.mirai.qa.base.BaseTest;
import com.mirai.qa.pages.web.HomePage;
import com.mirai.qa.pages.web.ShopPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Order(3)
@Epic("Web")
@Story("Shop")
@DisplayName("Web — Shop")
public class ShopTest extends BaseTest {

    @Override
    protected Browser.NewContextOptions contextOptions() {
        return super.contextOptions().setStorageStatePath(Paths.get("target/auth.json"));
    }

    @Test
    @DisplayName("Visitor can buy an item from the shop")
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
