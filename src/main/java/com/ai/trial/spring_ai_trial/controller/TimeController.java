package com.ai.trial.spring_ai_trial.controller;

import com.ai.trial.spring_ai_trial.tools.TimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tools")
public class TimeController {

  @Autowired
  @Qualifier("timeChatClient")
  private ChatClient chatClient;

  @Autowired
  TimeTools tools;

  @GetMapping(value = "/local-time", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> localTime(@RequestParam(name = "message") String message,
                                          @RequestHeader(name = "username") String userName) {
    String response = chatClient.prompt()
       .user(message)
       .tools(tools)
       .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, userName))
       .call()
       .content();
    return ResponseEntity.ok(response);
  }
}
