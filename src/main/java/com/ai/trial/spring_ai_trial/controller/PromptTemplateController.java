package com.ai.trial.spring_ai_trial.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PromptTemplateController {

  @Autowired
  private ChatClient chatClient;

  @Value("classpath:/templates/userPromptTemplate.st")
  private Resource template;

  String promptText =
     """
        A customer named {customerName} sent the following message:
                       "{customerMessage}"
        
        Write a polite and helpful email response addressing the issue.
        Maintain a professional tone and provide reassurance.
        
        Respond as if you're writing the email body only. Don't include subject,
        signature
        """;

  /*
  Option 1 to use prompt raw string
  @GetMapping("/email")
  public String email(@RequestParam(name = "customerName") String customerName, @RequestParam(name = "customerMessage") String customerMessage) {
    return chatClient
       .prompt()
       .system("""
               You are a professional customer service assistant which helps drafting email
                responses to improve the productivity of the customer support team
          """)
       .user(promptUserSpec -> promptUserSpec
          .text(promptText)
          .param("customerName", customerName)
          .param("customerMessage", customerMessage)
       )
       .call()
       .content();
  }

   */

//  Option 2 to use prompt template

  @GetMapping("/email")
  public String email(@RequestParam(name = "customerName") String customerName, @RequestParam(name = "customerMessage") String customerMessage) {
    return chatClient
       .prompt()
       .system("""
               You are a professional customer service assistant which helps drafting email
                responses to improve the productivity of the customer support team
          """)
       .user(promptUserSpec -> promptUserSpec
          .text(template)
          .param("customerName", customerName)
          .param("customerMessage", customerMessage)
       )
       .call()
       .content();
  }
}
