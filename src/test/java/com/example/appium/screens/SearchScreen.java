package com.example.appium.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.util.Comparator;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SearchScreen extends BaseScreen {
  private static final Logger LOG = LoggerFactory.getLogger(SearchScreen.class);

  private final By input = AppiumBy.id("search_edit_text");
  private final By suggestionRows = AppiumBy.id("linearLayout");
  private final By suggestionText = AppiumBy.id("text");

  public SearchScreen(AndroidDriver driver) {
    super(driver);
  }

  public SearchResultsScreen searchUsingSecondSuggestion(String query) {
    WebElement field = visible(input);
    field.clear();
    field.sendKeys(query);

    until(() -> {
      WebElement current = firstVisible(input);
      return current != null && query.equals(current.getText());
    });

    until(() -> {
      List<WebElement> rows =
          driver.findElements(suggestionRows).stream()
              .filter(WebElement::isDisplayed)
              .sorted(Comparator.comparingInt(element -> element.getLocation().getY()))
              .toList();

      if (rows.size() < 2) {
        return false;
      }

      boolean relevantSuggestions =
          rows.stream()
              .flatMap(row -> row.findElements(suggestionText).stream())
              .anyMatch(element -> element.getText().contains(query));

      if (!relevantSuggestions) {
        return false;
      }

      WebElement second = rows.get(1);

      if (!second.isEnabled()) {
        return false;
      }

      String selectedText = second.findElement(suggestionText).getText();

      LOG.info("Вибрано другу підказку «{}».", selectedText);

      second.click();
      return true;
    });

    until(() -> firstVisible(input) == null);

    return new SearchResultsScreen(driver);
  }
}
