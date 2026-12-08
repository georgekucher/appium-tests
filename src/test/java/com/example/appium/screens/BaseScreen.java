package com.example.appium.screens;

import com.example.appium.config.TestConfig;
import io.appium.java_client.android.AndroidDriver;
import java.util.function.Supplier;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

abstract class BaseScreen {
  protected final AndroidDriver driver;
  private final WebDriverWait wait;

  BaseScreen(AndroidDriver driver) {
    this.driver = driver;
    this.wait = new WebDriverWait(driver, TestConfig.TIMEOUT);
    wait.ignoring(StaleElementReferenceException.class);
  }

  protected WebElement firstVisible(By locator) {
    return firstVisible(driver, locator);
  }

  private WebElement firstVisible(SearchContext scope, By locator) {
    for (WebElement element : scope.findElements(locator)) {
      if (element.isDisplayed()) return element;
    }
    return null;
  }

  protected WebElement visible(By locator) {
    return until(() -> firstVisible(locator));
  }

  protected void click(By locator) {
    until(() -> clickIfAvailable(locator));
  }

  protected boolean clickIfAvailable(By locator) {
    return clickIfAvailable(driver, locator);
  }

  protected boolean clickIfAvailable(SearchContext scope, By locator) {
    WebElement element = firstVisible(scope, locator);
    if (element == null || !element.isEnabled()) return false;
    element.click();
    return true;
  }

  protected <T> T until(Supplier<T> condition) {
    return wait.until(ignored -> condition.get());
  }
}
