package com.ai.trial.spring_ai_trial.controller;

import com.ai.trial.spring_ai_trial.tools.HelpDeskTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tools")
public class HelpDeskController {

  @Autowired
  @Qualifier("helpDeskChatClient")
  private ChatClient chatClient;

  @Autowired
  HelpDeskTool helpDeskTool;

  @GetMapping("/helpdesk")
  public ResponseEntity<String> helpDeskChat(@RequestParam(name = "message") String message,
                                             @RequestHeader(name = "username") String userName) {

    String response = chatClient.prompt()
       .tools(helpDeskTool)
       .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, userName))
       .toolContext(Map.of("username", userName))
       .user(message)
       .call().content();

    return ResponseEntity.ok(response);
  }
}
