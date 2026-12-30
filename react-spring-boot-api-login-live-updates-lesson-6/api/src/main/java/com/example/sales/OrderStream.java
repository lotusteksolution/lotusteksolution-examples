package com.example.sales;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter.SseEventBuilder;

@Component
public class OrderStream {

  private static final long FIVE_MINUTES = Duration.ofMinutes(5).toMillis();

  private final List<SseEmitter> browsers = new CopyOnWriteArrayList<>();

  public SseEmitter connect() {
    var browser = new SseEmitter(FIVE_MINUTES);
    browser.onTimeout(browser::complete);
    browser.onError(error -> browsers.remove(browser));
    browser.onCompletion(() -> browsers.remove(browser));
    browsers.add(browser);
    send(browser, SseEmitter.event().comment("connected"));
    return browser;
  }

  public void publish(Order order) {
    browsers.forEach(browser -> send(browser, SseEmitter.event().name("order").data(order)));
  }

  @Scheduled(fixedRate = 20_000)
  void keepConnectionsOpen() {
    browsers.forEach(browser -> send(browser, SseEmitter.event().comment("ping")));
  }

  private void send(SseEmitter browser, SseEventBuilder event) {
    try {
      browser.send(event);
    } catch (IOException | IllegalStateException gone) {
      browsers.remove(browser);
    }
  }
}
