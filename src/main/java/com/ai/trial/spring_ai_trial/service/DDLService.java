package com.ai.trial.spring_ai_trial.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/*
Class to alter  "SPRING_AI_CHAT_MEMORY"  Table
"content" column to store text data from multiple languages
 */
@Component
public class DDLService {
  Logger logger = LoggerFactory.getLogger(DDLService.class);

  @Autowired
  JdbcTemplate jdbcTemplate;

  @PostConstruct
  public void alterColumnForMultiLanguage() {
    try {
      jdbcTemplate.execute("ALTER TABLE SPRING_AI_CHAT_MEMORY MODIFY COLUMN content TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
      logger.info("Successfully executed alterColumnForMultiLanguage");
    } catch(Exception e) {
      logger.info("Failed to execute alterColumnForMultiLanguage");
    }
  }
}
