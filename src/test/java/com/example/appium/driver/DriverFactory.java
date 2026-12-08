package com.example.appium.driver;

import com.example.appium.config.TestConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

public final class DriverFactory {
  private DriverFactory() {}

  public static AndroidDriver create() throws MalformedURLException {
    var options =
        new UiAutomator2Options()
            .setDeviceName("Android")
            .setAppPackage(TestConfig.APP_PACKAGE)
            .setAppActivity(System.getProperty("app.activity", TestConfig.APP_ACTIVITY))
            .setNewCommandTimeout(Duration.ofSeconds(120));
    options.setCapability("appium:settings[waitForIdleTimeout]", 1_000);
    if (!TestConfig.UDID.isBlank()) options.setUdid(TestConfig.UDID);
    return new AndroidDriver(URI.create(TestConfig.SERVER_URL).toURL(), options);
  }
}
