package com.ai.trial.spring_ai_trial.advisors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.stereotype.Component;

@Component
public class TokenAuditAdvisor implements CallAdvisor {
  private static final Logger logger = LoggerFactory.getLogger(TokenAuditAdvisor.class);

  @Override
  public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
    ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);
    Usage tokenUsage = chatClientResponse.chatResponse().getMetadata().getUsage();
    logger.info("Total Tokens used by LLM : {}", tokenUsage);

    return chatClientResponse;
  }

  @Override
  public String getName() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getOrder() {
    return 1;
  }
}
