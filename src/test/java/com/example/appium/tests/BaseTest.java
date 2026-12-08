package com.example.appium.tests;

import com.example.appium.config.TestConfig;
import com.example.appium.driver.DriverFactory;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.AndroidStartScreenRecordingOptions;
import io.qameta.allure.Allure;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.Base64;
import java.util.function.Supplier;
import org.openqa.selenium.OutputType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IHookCallBack;
import org.testng.IHookable;
import org.testng.ITestResult;
import org.testng.annotations.*;

public abstract class BaseTest implements IHookable {
  private static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);
  protected AndroidDriver driver;
  private boolean recordingStarted;

  @BeforeMethod(description = "Запустити YouTube і почати запис екрана")
  public void setUp() throws Exception {
    driver = DriverFactory.create();
    driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    try {
      driver.startRecordingScreen(
          new AndroidStartScreenRecordingOptions()
              .withTimeLimit(Duration.ofMinutes(10))
              .withBitRate(2_000_000));
      recordingStarted = true;
    } catch (RuntimeException e) {
      LOG.warn("Не вдалося почати запис екрана.", e);
    }
  }

  @Override
  public void run(IHookCallBack callback, ITestResult result) {
    callback.runTestMethod(result);
    Allure.step("Вкладення", () -> {
      if (result.getThrowable() != null) saveDiagnostics(result.getName());
      if (recordingStarted) saveRecording(result.getName());
    });
  }

  @AfterMethod(alwaysRun = true, description = "Закрити YouTube і завершити сесію Appium")
  public void tearDown(ITestResult result) throws Exception {
    if (driver == null) return;

    try (AutoCloseable ignored = driver::quit) {
      driver.terminateApp(TestConfig.APP_PACKAGE);
    } catch (Exception cleanupFailure) {
      Throwable testFailure = result.getThrowable();
      if (testFailure == null) throw cleanupFailure;
      testFailure.addSuppressed(cleanupFailure);
    } finally {
      recordingStarted = false;
      driver = null;
    }
  }

  private void saveRecording(String testName) {
    try {
      String recording = driver.stopRecordingScreen();
      if (recording == null || recording.isBlank()) {
        LOG.warn("Appium не повернув запис екрана.");
        return;
      }

      Path folder = Files.createDirectories(Path.of("target", "videos"));
      Path video = folder.resolve(testName + "-" + driver.getSessionId() + ".mp4");
      Files.write(video, Base64.getDecoder().decode(recording));
      LOG.info("Запис екрана збережено у файлі {}.", video);
      attach("Запис екрана", "video/mp4", ".mp4", video);
    } catch (IOException | RuntimeException e) {
      LOG.warn("Не вдалося зберегти запис екрана.", e);
    }
  }

  private void saveDiagnostics(String testName) {
    Path folder = Path.of("target", "diagnostics", testName + "-" + System.currentTimeMillis());
    try {
      Files.createDirectories(folder);
    } catch (IOException | RuntimeException e) {
      LOG.warn("Не вдалося створити каталог для діагностики.", e);
      return;
    }

    saveDiagnostic(
        folder.resolve("screenshot.png"),
        "Знімок екрана після помилки",
        "image/png",
        ".png",
        () -> driver.getScreenshotAs(OutputType.BYTES));
    saveDiagnostic(
        folder.resolve("page-source.xml"),
        "Ієрархія інтерфейсу Android",
        "application/xml",
        ".xml",
        () -> driver.getPageSource().getBytes(StandardCharsets.UTF_8));
  }

  private void saveDiagnostic(
      Path path, String name, String type, String extension, Supplier<byte[]> capture) {
    try {
      Files.write(path, capture.get());
      attach(name, type, extension, path);
    } catch (IOException | RuntimeException e) {
      LOG.warn("Не вдалося зберегти файл {}.", path, e);
    }
  }

  private void attach(String name, String type, String extension, Path path) {
    try (var content = Files.newInputStream(path)) {
      Allure.addAttachment(name, type, content, extension);
    } catch (IOException | RuntimeException e) {
      LOG.warn("Не вдалося додати файл {} до звіту Allure.", path, e);
    }
  }
}
