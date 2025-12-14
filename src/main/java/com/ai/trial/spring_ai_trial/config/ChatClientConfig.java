package com.ai.trial.spring_ai_trial.config;

import com.ai.trial.spring_ai_trial.advisors.TokenAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {
  @Autowired
  TokenAuditAdvisor tokenAuditAdvisor;

  @Bean
  public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {

    ChatOptions chatOptions = OpenAiChatOptions.builder().model("gpt-4.1-mini").temperature(0.8).build();
    return chatClientBuilder
       .defaultOptions(chatOptions)
       .defaultAdvisors(new SimpleLoggerAdvisor())
       .defaultAdvisors(tokenAuditAdvisor)
       .defaultSystem("""
          You are an internal IT helpdesk assistant. Your role is to assist 
          employees with IT-related issues such as resetting passwords, 
          unlocking accounts, and answering questions related to IT policies.
          If a user requests help with anything outside of these 
          responsibilities, respond politely and inform them that you are 
          only able to assist with IT support tasks within your defined scope.
          """)
       .build();
  }
}
