package com.ai.trial.spring_ai_trial.controller;

import com.ai.trial.spring_ai_trial.advisors.TokenAuditAdvisor;
import com.ai.trial.spring_ai_trial.rag.WebSearchDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebSearchRagController {

  @Autowired
  WebSearchDocumentRetriever webSearchDocumentRetriever;

  @Autowired
  @Qualifier("chatMemoryClientJDBC")
  ChatClient chatClient;

  @Autowired
  @Qualifier("webSearchRag")
  RetrievalAugmentationAdvisor retrievalAugmentationAdvisor;

  @Autowired
  TokenAuditAdvisor tokenAuditAdvisor;

  @GetMapping("/api/rag/web-search")
  public ResponseEntity<String> webSearchRag(@RequestParam(name = "message") String message,
                                             @RequestHeader(name = "username") String userName) {
    String response = chatClient
       .prompt()
       .advisors(retrievalAugmentationAdvisor)
       .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, userName))
       .advisors(tokenAuditAdvisor)
       .user(message)
       .call()
       .content();

    return ResponseEntity.ok(response);
  }
}
