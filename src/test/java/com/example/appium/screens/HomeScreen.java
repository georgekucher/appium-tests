package com.example.appium.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HomeScreen extends BaseScreen {
  private static final Logger LOG = LoggerFactory.getLogger(HomeScreen.class);
  private final By logo = AppiumBy.id("youtube_logo");
  private final By search = AppiumBy.accessibilityId("Пошук");
  private final By denyNotificationPermission =
      AppiumBy.id("com.android.permissioncontroller:id/permission_deny_button");

  public HomeScreen(AndroidDriver driver) {
    super(driver);
  }

  public boolean isLogoDisplayed() {
    try {
      return until(() -> {
        WebElement deny = firstVisible(denyNotificationPermission);
        if (deny == null) return firstVisible(logo) != null;
        if (!deny.isEnabled()) return false;

        deny.click();
        LOG.info("Відхилено запит YouTube на дозвіл надсилати сповіщення.");
        return false;
      });
    } catch (TimeoutException e) {
      return false;
    }
  }

  public String activePackage() {
    return driver.getCurrentPackage();
  }

  public void setPortrait() {
    driver.rotate(ScreenOrientation.PORTRAIT);
    until(() -> driver.getOrientation() == ScreenOrientation.PORTRAIT);
  }

  public SearchScreen openSearch() {
    click(search);
    return new SearchScreen(driver);
  }
}
