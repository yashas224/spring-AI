package com.ai.trial.spring_ai_trial;

import com.ai.trial.spring_ai_trial.controller.ChatMemoryController;
import com.ai.trial.spring_ai_trial.controller.PromptStuffingController;
import org.junit.jupiter.api.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SpringAiTrialApplicationTests {
  // RAG case
  @Autowired
  PromptStuffingController promptStuffingController;

  // non RAG case
  @Autowired
  ChatMemoryController chatMemoryController;

  @Autowired
  ChatModel chatModel;

  @Value("classpath:/templates/systemPromptTemplate.st")
  Resource systemPromptTemplate;

  RelevancyEvaluator relevancyEvaluator;
  FactCheckingEvaluator factCheckingEvaluator;

  @BeforeAll
  void setUp() {
    ChatClient.Builder builder = ChatClient.builder(chatModel).defaultAdvisors(new SimpleLoggerAdvisor());
    relevancyEvaluator = new RelevancyEvaluator(builder);
    factCheckingEvaluator = new FactCheckingEvaluator(builder);
  }

  @Test
  @DisplayName("evaluate Relevancy for basic Question related to India")
  @Timeout(value = 30, unit = TimeUnit.SECONDS)
  void evaluateChatMemoryControllerRelevancy() {
    // given
    String question = "What is the capital of India?";

    // LLM AIResponse
    String AIResponse = chatMemoryController.chat(question, UUID.randomUUID().toString()).getBody();

    EvaluationRequest evaluationRequest = new EvaluationRequest(question, AIResponse);

    EvaluationResponse evaluationResponse = relevancyEvaluator.evaluate(evaluationRequest);

    Assertions.assertTrue(evaluationResponse.isPass());
  }

  @Test
  @DisplayName("evaluate Factual Accuracy for Gravity related Question")
  @Timeout(value = 300, unit = TimeUnit.SECONDS)
  void evaluateChatMemoryControllerFactualAccuracy() {
    String question = "Who discovered  law of Gravity  ?";

    String AIResponse = chatMemoryController.chat(question, UUID.randomUUID().toString()).getBody();

    EvaluationRequest evaluationRequest = new EvaluationRequest(question, AIResponse);

    EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);

    Assertions.assertTrue(evaluationResponse.isPass());
  }

  @Test
  @DisplayName("evaluate Factual Accuracy for RAG flow for HR policy related Question")
  @Timeout(value = 300, unit = TimeUnit.SECONDS)
  void evaluatePromptStuffingControllerRAGFactualAccuracy() throws IOException {
    String question = "What is my  Paternity leave duration ?";

    String AIResponse = promptStuffingController.promptStuffing(question);

    String systemPromptText = systemPromptTemplate.getContentAsString(StandardCharsets.UTF_8);
    EvaluationRequest evaluationRequest = new EvaluationRequest(question, List.of(new Document(systemPromptText)), AIResponse);

    EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);

    Assertions.assertTrue(evaluationResponse.isPass());
  }
}
