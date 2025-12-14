package com.ai.trial.spring_ai_trial.controller;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/self-evaluating/")
public class SelfEvaluatingController {
  @Autowired
  private ChatClient chatClient;

  @Value("classpath:/templates/systemPromptTemplate.st")
  private Resource systemPromptTemplate;

  private FactCheckingEvaluator factCheckingEvaluator;

  @Autowired
  ChatModel chatModel;

  @PostConstruct
  void initEvaluator() {
    ChatClient.Builder builder = ChatClient.builder(chatModel).defaultAdvisors(new SimpleLoggerAdvisor());
    factCheckingEvaluator = new FactCheckingEvaluator(builder);
  }

  @GetMapping("/prompt-stuffing")
  public ResponseEntity<String> promptStuffing(@RequestParam(name = "message") String message) throws IOException {
    String response = chatClient
       .prompt()
       .system(systemPromptTemplate)
       .user(message)
       .call()
       .content();

    return validateResponse(message, response) ? ResponseEntity.ok(response) :
       new ResponseEntity<>("Not able to process the request", HttpStatus.INTERNAL_SERVER_ERROR);
  }

  private boolean validateResponse(String message, String response) {
    try {
      String context = systemPromptTemplate.getContentAsString(StandardCharsets.UTF_8);
      EvaluationRequest evaluationRequest = new EvaluationRequest(message, List.of(new Document(context)), response);
      return factCheckingEvaluator.evaluate(evaluationRequest).isPass();
    } catch(IOException e) {
      return false;
    }
  }
}
