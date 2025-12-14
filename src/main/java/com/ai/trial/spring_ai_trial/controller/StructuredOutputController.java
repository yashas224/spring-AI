package com.ai.trial.spring_ai_trial.controller;

import com.ai.trial.spring_ai_trial.model.CountryCities;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class StructuredOutputController {

  private final ChatClient chatClient;

  public StructuredOutputController(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
  }

  @GetMapping("/chat-pojo")
  public ResponseEntity<CountryCities> chatStructuredOutput(@RequestParam(name = "message") String message) {
    CountryCities response = chatClient
       .prompt()
       .advisors(new SimpleLoggerAdvisor())
       .user(message)
       .call()
       .entity(CountryCities.class);

    return ResponseEntity.ok(response);
  }

  @GetMapping("/chat-list")
  public ResponseEntity<List<String>> chatStructuredOutputList(@RequestParam(name = "message") String message) {
    List<String> response = chatClient
       .prompt()
       .advisors(new SimpleLoggerAdvisor())
       .user(message)
       .call()
       .entity(new ListOutputConverter());

    return ResponseEntity.ok(response);
  }

  @GetMapping("/chat-map")
  public ResponseEntity<Map<String, Object>> chatStructuredOutputMap(@RequestParam(name = "message") String message) {
    Map<String, Object> response = chatClient
       .prompt()
       .advisors(new SimpleLoggerAdvisor())
       .user(message)
       .call()
       .entity(new MapOutputConverter());

    return ResponseEntity.ok(response);
  }

  @GetMapping("/chat-pojolist")
  public ResponseEntity<List<CountryCities>> chatStructuredOutputPojolist(@RequestParam(name = "message") String message) {
    List<CountryCities> response = chatClient
       .prompt()
       .advisors(new SimpleLoggerAdvisor())
       .user(message)
       .call()
       .entity(new ParameterizedTypeReference<List<CountryCities>>() {
       });

    return ResponseEntity.ok(response);
  }
}
