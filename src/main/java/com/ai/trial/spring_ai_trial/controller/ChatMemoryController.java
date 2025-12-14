package com.ai.trial.spring_ai_trial.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ChatMemoryController {

  private final ChatClient chatMemoryClient;

  public ChatMemoryController(@Qualifier("chatMemoryClientJDBC") ChatClient chatMemoryClient) {
    this.chatMemoryClient = chatMemoryClient;
  }

  @GetMapping("/chat-memory")
  public ResponseEntity<String> chat(@RequestParam(name = "message") String message,
                                     @RequestHeader(name = "username") String userName) {
    return ResponseEntity.ok(chatMemoryClient
       .prompt()
       .user(message)
       .advisors(
          advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, userName)
       )
       .call()
       .content());
  }
}
