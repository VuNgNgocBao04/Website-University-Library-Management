package vn.edu.library.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vn.edu.library.service.LiveUpdateService;

@RestController
@RequiredArgsConstructor
public class LiveUpdateController {

  private final LiveUpdateService updates;

  @GetMapping(value = "/api/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter events() {
    return updates.subscribe();
  }
}
