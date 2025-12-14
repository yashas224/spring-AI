package com.ai.trial.spring_ai_trial.config;

import com.ai.trial.spring_ai_trial.advisors.TokenAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChatMemoryClientConfig {
  @Autowired
  TokenAuditAdvisor tokenAuditAdvisor;

  @Autowired
  JdbcChatMemoryRepository jdbcChatMemoryRepository;

  // in-memory storage using default  ChatMemoryRepository - InMemoryChatMemoryRepository
  @Bean("chatMemoryClient")
  public ChatClient chatClient(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory) {
    Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
    return chatClientBuilder
       .defaultAdvisors(List.of(new SimpleLoggerAdvisor(), memoryAdvisor))
       .build();
  }

  //  storage using default  ChatMemoryRepository - JdbcChatMemoryRepository

  @Bean("chatMemoryClientJDBC")
  public ChatClient JDBCMemoryChatClient(ChatClient.Builder chatClientBuilder) {
    ChatMemory jdbcChatMemory = MessageWindowChatMemory.builder()
       .chatMemoryRepository(jdbcChatMemoryRepository)
       .maxMessages(10)
       .build();
    Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(jdbcChatMemory).build();
    return chatClientBuilder
       .defaultAdvisors(List.of(new SimpleLoggerAdvisor(), memoryAdvisor))
       .build();
  }
}
