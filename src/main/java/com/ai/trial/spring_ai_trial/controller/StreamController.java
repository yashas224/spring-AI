package com.ai.trial.spring_ai_trial.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class StreamController {

  @Autowired
  ChatClient chatClient;

  @GetMapping("/stream-chat")
  public Flux<String> streamChat(@RequestParam(name = "message") String message) {
    Flux<String> output = chatClient.prompt()
       .user(message)
       .stream()
       .content();
    return output;
  }
}

