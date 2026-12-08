package com.example.appium.tests;

import com.example.appium.config.TestConfig;
import com.example.appium.screens.*;
import com.example.appium.utils.RandomDataGenerator;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class YouTubeSubscriptionTest extends BaseTest {
  private static final Logger LOG = LoggerFactory.getLogger(YouTubeSubscriptionTest.class);

  @Test(
      description =
          "YouTube просить гостя увійти під час підписки на канал автора четвертого звичайного відео")
  public void guestIsAskedToSignInWhenSubscribing() {
    HomeScreen home = new HomeScreen(driver);
    Allure.step("Перевірити головний екран YouTube і встановити портретну орієнтацію", () -> {
      Assert.assertTrue(home.isLogoDisplayed(), "На головному екрані має відображатися логотип YouTube.");
      Assert.assertEquals(
          home.activePackage(), TestConfig.APP_PACKAGE, "Активний пакет застосунку має належати YouTube.");
      home.setPortrait();
    });

    String query = RandomDataGenerator.numericQuery();
    LOG.info("Числовий запит для пошуку - {}.", query);
    SearchResultsScreen results =
        Allure.step(
            "Ввести запит «" + query + "» і вибрати другу підказку",
            () -> home.openSearch().searchUsingSecondSuggestion(query));
    VideoScreen video = Allure.step("Відкрити четверте звичайне відео", () -> results.openRegularVideo(4));
    ChannelScreen channel = Allure.step("Натиснути аватар і відкрити канал автора", video::openAuthorChannel);
    Allure.step("Натиснути «Підписатися» на сторінці каналу", channel::subscribe);
    Allure.step("Перевірити текст «Увійти» в запиті на вхід", channel::waitForSignInPrompt);
  }
}
