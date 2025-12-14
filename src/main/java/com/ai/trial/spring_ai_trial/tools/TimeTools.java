package com.ai.trial.spring_ai_trial.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

@Service
public class TimeTools {

  Logger logger = LoggerFactory.getLogger(TimeTools.class.getSimpleName());

  @Tool(name = "getCurrentLocalTime", description = "Get the current date and time in the user's timezone")
  String getCurrentDateTime() {
    logger.info("--------------------Calling getCurrentDateTime from Tool calling----------------------------------------");
    return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
  }

  @Tool(name = "getCurrentTime",
     description = "Get the current time in the specified time zone.")
  public String getCurrentTime(@ToolParam(
     description = "Value representing the time zone") String timeZone) {
    logger.info("--------------------Returning the current time in the timezone {}", timeZone);
    return LocalTime.now(ZoneId.of(timeZone)).toString();
  }
}
