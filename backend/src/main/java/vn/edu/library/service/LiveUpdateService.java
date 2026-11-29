package vn.edu.library.service;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class LiveUpdateService {

  private final Set<SseEmitter> clients = ConcurrentHashMap.newKeySet();

  public SseEmitter subscribe() {
    var emitter = new SseEmitter(30L * 60 * 1000);
    clients.add(emitter);
    Runnable remove = () -> clients.remove(emitter);
    emitter.onCompletion(remove);
    emitter.onTimeout(() -> {
      remove.run();
      emitter.complete();
    });
    emitter.onError(error -> remove.run());
    try {
      emitter.send(SseEmitter.event().comment("connected"));
    } catch (IOException error) {
      remove.run();
      emitter.completeWithError(error);
    }
    return emitter;
  }

  public void publish() {
    for (var emitter : clients) {
      try {
        emitter.send(SseEmitter.event().name("library-updated").data("refresh"));
      } catch (IOException | IllegalStateException error) {
        clients.remove(emitter);
        emitter.completeWithError(error);
      }
    }
  }
}
