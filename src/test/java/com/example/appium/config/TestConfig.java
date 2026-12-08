package com.example.appium.config;

import java.time.Duration;

public final class TestConfig {
  public static final String APP_PACKAGE = "com.google.android.youtube";
  public static final String APP_ACTIVITY = ".app.honeycomb.Shell$HomeActivity";
  public static final String SERVER_URL = System.getProperty("appium.url", "http://127.0.0.1:4723");
  public static final String UDID = System.getProperty("device.udid", "");
  public static final Duration TIMEOUT = Duration.ofSeconds(Long.getLong("wait.seconds", 5));
  public static final int MAX_SCROLLS = Integer.getInteger("max.scrolls", 35);

  private TestConfig() {}
}
