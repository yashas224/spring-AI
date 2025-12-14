package com.ai.trial.spring_ai_trial.controller;

import com.ai.trial.spring_ai_trial.advisors.TokenAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rag")
public class RAGController {

  private final ChatClient chatClient;
  private final VectorStore vectorStore;

  @Autowired
  TokenAuditAdvisor tokenAuditAdvisor;

  @Autowired
  @Qualifier("RAGAdvisor")
  RetrievalAugmentationAdvisor retrievalAugmentationAdvisor;

  @Value("classpath:/templates/systemPromptRandomDataTemplate.st")
  private Resource systemResource;

  @Value("classpath:/templates/policy-hr-template.st")
  private Resource policyResource;

  public RAGController(@Qualifier("chatMemoryClientJDBC") ChatClient chatClient, VectorStore vectorStore) {
    this.chatClient = chatClient;
    this.vectorStore = vectorStore;
  }

  @GetMapping("/random-chat")
  public ResponseEntity<String> randomChat(@RequestParam(name = "message") String message,
                                           @RequestHeader(name = "username") String userName) {

    SearchRequest searchRequest = SearchRequest.builder().query(message).topK(10).similarityThreshold(0.5).build();
    List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);
    String similarCOntext = similarDocs.stream().map(doc -> doc.getText()).collect(Collectors.joining(System.lineSeparator()));

    String response = chatClient
       .prompt()
       .system(promptSystemSpec -> promptSystemSpec.text(systemResource).param("documents", similarCOntext))
       .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, userName))
       .advisors()
       .user(message)
       .call()
       .content();

    return ResponseEntity.ok(response);
  }

  @GetMapping("/policy-chat")
  public ResponseEntity<String> policyChat(@RequestParam(name = "message") String message,
                                           @RequestHeader(name = "username") String userName) {

    SearchRequest searchRequest = SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
    List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);
    String similarCOntext = similarDocs.stream().map(doc -> doc.getText()).collect(Collectors.joining(System.lineSeparator()));

    String response = chatClient
       .prompt()
       .system(promptSystemSpec -> promptSystemSpec.text(policyResource).param("documents", similarCOntext))
       .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, userName))
       .advisors(tokenAuditAdvisor)
       .user(message)
       .call()
       .content();

    return ResponseEntity.ok(response);
  }

  @GetMapping(value = "/policy-chat-v2", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> policyChatV1(@RequestParam(name = "message") String message,
                                             @RequestHeader(name = "username") String userName) {
    String response = chatClient
       .prompt()
       .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, userName))
       .advisors(retrievalAugmentationAdvisor)
       .advisors(tokenAuditAdvisor)
       .user(message)
       .call()
       .content();

    return ResponseEntity.ok(response);
  }
}
