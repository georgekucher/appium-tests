package com.example.appium.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VideoScreen extends BaseScreen {
  private static final Logger LOG = LoggerFactory.getLogger(VideoScreen.class);

  private static final Duration VIDEO_READY_TIMEOUT = Duration.ofSeconds(20);
  private static final String ENGAGEMENT_PANEL =
      "//*[@resource-id='com.google.android.youtube:id/engagement_panel']";

  private final By authorAvatar =
      By.xpath(
          "//*[@resource-id='com.google.android.youtube:id/watch_list']"
              + "//*[@clickable='true' and "
              + "starts-with(@content-desc,'Підписатися на канал')]"
              + "/../preceding-sibling::*"
              + "[@clickable='true' and .//android.widget.ImageView][1]");
  private final By mixCloseButton =
      By.xpath(
          ENGAGEMENT_PANEL
              + "[.//*[@resource-id='com.google.android.youtube:id/title' and starts-with(@text,'Мікс')]]//*[@resource-id='com.google.android.youtube:id/close_button']");
  private final By productsPanel =
      By.xpath(
          ENGAGEMENT_PANEL
              + "[.//*[@text='Товари' or @content-desc='Товари' or contains(@content-desc,'позначив тегами наведені нижче товари')]]");
  private final By productsCloseButton = AppiumBy.id("close_button");
  private final By adPanelCloseButton = AppiumBy.accessibilityId("Закрити рекламну панель");
  private final By channelHeader = AppiumBy.id("collapsing_header_container");

  public VideoScreen(AndroidDriver driver) {
    super(driver);
  }

  public ChannelScreen openAuthorChannel() {
    clickAuthorAvatar();
    LOG.info("Натиснуто аватар автора відео.");
    visible(channelHeader);
    LOG.info("Відкрито канал автора.");

    return new ChannelScreen(driver);
  }

  private void clickAuthorAvatar() {
    new WebDriverWait(driver, VIDEO_READY_TIMEOUT)
        .pollingEvery(Duration.ofSeconds(1))
        .ignoring(StaleElementReferenceException.class)
        .withMessage(
            "Аватар автора не став доступним для натискання після обробки реклами й панелей.")
        .until(ignored -> {
          if (clickIfAvailable(adPanelCloseButton)) {
            LOG.info("Закрито рекламну панель.");
            return false;
          }
          if (clickIfAvailable(mixCloseButton)) {
            LOG.info("Закрито панель «Мікс».");
            return false;
          }
          WebElement products = firstVisible(productsPanel);
          if (products != null) {
            if (!clickIfAvailable(products, productsCloseButton)) driver.navigate().back();
            LOG.info("Закрито панель «Товари».");
            return false;
          }
          return clickIfAvailable(authorAvatar);
        });
  }
}
