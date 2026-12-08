package com.example.appium.screens;

import com.example.appium.config.TestConfig;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SearchResultsScreen extends BaseScreen {
  private static final Logger LOG = LoggerFactory.getLogger(SearchResultsScreen.class);

  private final By resultsList = AppiumBy.id("results");
  private final By videoCards =
      By.xpath(
          """
          //android.support.v7.widget.RecyclerView[@resource-id='com.google.android.youtube:id/results']
          /android.view.ViewGroup/android.view.ViewGroup[
            @clickable='true'
            and ends-with(normalize-space(@content-desc), ' – відтворити відео')
            and not(
              starts-with(@content-desc, 'Реклама')
              or starts-with(@content-desc, 'Список відтворення')
              or starts-with(@content-desc, 'Мікс')
              or ends-with(normalize-space(@content-desc), ' - Прямі трансляції – відтворити відео')
            )
          ]\
          """);
  private final By watchPlayer = AppiumBy.id("watch_player");

  public SearchResultsScreen(AndroidDriver driver) {
    super(driver);
  }

  public VideoScreen openRegularVideo(int position) {
    if (position < 1) {
      throw new IllegalArgumentException("Номер відео в результатах має бути більшим за нуль.");
    }

    Set<String> seen = new HashSet<>();

    visible(resultsList);

    List<Card> cards = waitForChangedCards(List.of(), TestConfig.TIMEOUT);

    for (int page = 0; page <= TestConfig.MAX_SCROLLS; page++) {
      for (Card card : cards) {
        if (!seen.add(card.description())) continue;

        LOG.info("Знайдено звичайне відео №{}. {}", seen.size(), card.description());
        if (seen.size() == position) {
          openCard(card.description(), position);
          return new VideoScreen(driver);
        }
      }

      if (page == TestConfig.MAX_SCROLLS) {
        break;
      }

      List<Card> previous = cards;

      if (previous.isEmpty()) {
        LOG.debug("Звичайних відео на екрані немає. Прокручуємо...");
      }
      boolean more = scrollDown();

      cards = waitForChangedCards(previous, Duration.ofSeconds(previous.isEmpty() ? 2 : 6));

      if (!more && !cards.isEmpty() && cards.equals(previous)) {
        break;
      }
    }

    throw new org.openqa.selenium.NoSuchElementException(
        "Не знайдено звичайне відео №"
            + position
            + ". Кількість знайдених унікальних карток - "
            + seen.size()
            + ".");
  }

  private void openCard(String description, int position) {
    until(() -> clickCard(description, position));

    new WebDriverWait(driver, TestConfig.TIMEOUT)
        .withMessage("Не відкрилася сторінка перегляду вибраного відео.")
        .until(d -> firstVisible(watchPlayer) != null);

    LOG.info("Відкрито сторінку перегляду відео.");
  }

  private boolean clickCard(String description, int position) {
    for (WebElement element : driver.findElements(videoCards)) {
      if (!description.equals(element.getDomAttribute("content-desc"))
          || !element.isDisplayed()
          || !element.isEnabled()) {
        continue;
      }

      LOG.info("Відкриваємо звичайне відео №{}. {}", position, description);
      element.click();
      return true;
    }
    return false;
  }

  private List<Card> snapshot() {
    List<Card> cards = new ArrayList<>();
    for (WebElement element : driver.findElements(videoCards)) {
      if (!element.isDisplayed()) continue;

      String description = element.getDomAttribute("content-desc");
      if (description == null || description.isBlank()) continue;

      Rectangle bounds = element.getRect();
      cards.add(new Card(description, bounds.getY(), bounds.getY() + bounds.getHeight()));
    }
    cards.sort(Comparator.comparingInt(Card::top));
    return cards;
  }

  private List<Card> waitForChangedCards(List<Card> previous, Duration timeout) {
    try {
      return new WebDriverWait(driver, timeout)
          .ignoring(StaleElementReferenceException.class)
          .until(d -> {
            List<Card> current = snapshot();
            return !current.isEmpty() && !current.equals(previous) ? current : null;
          });
    } catch (TimeoutException e) {
      return until(this::snapshot);
    }
  }

  private boolean scrollDown() {
    Rectangle area = Objects.requireNonNull(until(() -> firstVisible(resultsList))).getRect();
    return Boolean.TRUE.equals(
        driver.executeScript(
            "mobile: scrollGesture",
            Map.of(
                "left",
                area.getX() + 10,
                "top",
                area.getY() + 10,
                "width",
                area.getWidth() - 20,
                "height",
                area.getHeight() - 20,
                "direction",
                "down",
                "percent",
                0.55)));
  }

  private record Card(String description, int top, int bottom) {}
}
