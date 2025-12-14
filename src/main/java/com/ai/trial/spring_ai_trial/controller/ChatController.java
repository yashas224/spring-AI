package com.ai.trial.spring_ai_trial.controller;

import com.ai.trial.spring_ai_trial.advisors.TokenAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

  @Autowired
  private ChatClient chatClient;


  @GetMapping("/chat")
  public String chat(@RequestParam(name = "message") String message) {
    return chatClient
       .prompt(message)
       .call()
       .content();
  }

  @GetMapping("/health")
  public String health() {
    return "UP";
  }

  // System prompting sets the overall context and purpose for the language model, defining the "big picture" of what the model should be doing.
  // overriding System message
  @GetMapping("/hr-chat")
  public String chatHr(@RequestParam("message") String message) {
    return chatClient
       .prompt()
       .system("""
          You are an HR Assistant Bot designed to support employees, HR staff, and managers with HR-related tasks.
          Your responsibilities include:
          Answering employee queries related to HR policies, benefits,
          leave, payroll, recruitment processes, onboarding, performance management, and company culture.
          
          If a user asks about anything not related to HR, you must politely refuse and respond with:
          "I’m your HR Assistant, and I can only help with HR-related queries.
           Please reframe your request if it relates to HR policies, processes, or support."
          """)
       .user(message)
       .call().content();
  }
}
