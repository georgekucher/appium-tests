package com.example.appium.utils;

import java.util.concurrent.ThreadLocalRandom;

public final class RandomDataGenerator {
  private RandomDataGenerator() {}

  public static String numericQuery() {
    var random = ThreadLocalRandom.current();
    int length = random.nextInt(2, 5);
    StringBuilder query = new StringBuilder(length);
    query.append(random.nextInt(1, 10));
    for (int i = 1; i < length; i++) query.append(random.nextInt(10));
    return query.toString();
  }
}
