package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class HomePage extends BasePage {

    private final By locationPrompt = AppiumBy.accessibilityId("Onde será o atendimento?");
    private final By categoriesTitle = exactText("Categorias");
    private final By homeTab = By.xpath("//*[@resource-id='catalog_tab' and @content-desc='Início']");
    private final By categoriesTab = By.xpath("//*[@resource-id='Categories_tab' and @content-desc='Categorias']");
    private final By ordersTab = By.xpath("//*[@resource-id='orders_tab' and @content-desc='Pedidos']");
    private final By profileTab = By.xpath("//*[@resource-id='account_tab' and @content-desc='Perfil']");
    private final By seeAllCategoriesButton = By.xpath("//*[@resource-id='seeAll' and @text='Ver tudo']");

    public void waitForHomeScreen() {
        waitForVisibility(locationPrompt);
        waitForVisibility(categoriesTitle);
        waitForVisibility(homeTab);
        waitForVisibility(profileTab);
    }

    public boolean isHomeScreenDisplayed() {
        return isPresent(locationPrompt)
                && isPresent(categoriesTitle)
                && isPresent(homeTab)
                && isPresent(profileTab);
    }

    public boolean isHomeNavigationAvailable() {
        return isPresent(homeTab)
                && isPresent(categoriesTab)
                && isPresent(ordersTab)
                && isPresent(profileTab);
    }

    public boolean isCatalogReady() {
        return isPresent(locationPrompt)
                && isPresent(categoriesTitle)
                && isPresent(seeAllCategoriesButton);
    }
}
