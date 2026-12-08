package com.example.appium.screens;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChannelScreen extends BaseScreen {
  private static final Logger LOG = LoggerFactory.getLogger(ChannelScreen.class);

  private final By subscribeButton =
      By.xpath("//*[starts-with(@content-desc,'Підписатися на канал')]");
  private final By signInPrompt = By.xpath("//*[@text='Увійти']");

  public ChannelScreen(AndroidDriver driver) {
    super(driver);
  }

  public void subscribe() {
    click(subscribeButton);
    LOG.info("Натиснуто кнопку «Підписатися» на сторінці каналу.");
  }

  public void waitForSignInPrompt() {
    visible(signInPrompt);
  }
}
