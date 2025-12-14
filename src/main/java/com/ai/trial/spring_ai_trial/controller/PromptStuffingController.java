package com.ai.trial.spring_ai_trial.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PromptStuffingController {
  @Autowired
  private ChatClient chatClient;

  @Value("classpath:/templates/systemPromptTemplate.st")
  private Resource systemPromptTemplate;

  @GetMapping("/prompt-stuffing")
  public String promptStuffing(@RequestParam(name = "message") String message) {
    return chatClient
       .prompt()
       .system(systemPromptTemplate)
       .user(message)
       .call()
       .content();
  }

  @GetMapping("/prompt-stuffing-test")
  public ChatClientResponse test(@RequestParam(name = "message") String message) {
    return chatClient
       .prompt()
       .system(systemPromptTemplate)
       .user(message)
       .call()
       .chatClientResponse();
  }
}
