package com.ai.trial.spring_ai_trial.tools;

import com.ai.trial.spring_ai_trial.entity.HelpDeskTicket;
import com.ai.trial.spring_ai_trial.model.TicketRequest;
import com.ai.trial.spring_ai_trial.service.HelpDeskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HelpDeskTool {
  Logger logger = LoggerFactory.getLogger(HelpDeskTool.class);

  @Autowired
  HelpDeskService helpDeskService;

  @Tool(description = "Create HelpDesk Ticket for an issue")
  public String createHelpDeskTicket(@ToolParam(description = "Details to create a support ticket ")
                                     TicketRequest ticketRequest, ToolContext toolContext) {

    String username = (String) toolContext.getContext().get("username");
    HelpDeskTicket helpDeskTicket = helpDeskService.createTicket(ticketRequest, username);
    logger.info("--------------------------- inside HelpDeskTool.createHelpDeskTicket for username {} ", username);
    return "Ticket #" + helpDeskTicket.getId() + "created successfully for user " + helpDeskTicket.getUsername();
  }

  @Tool(description = "Get HelpDesk Ticket list  for a username")
  public List<HelpDeskTicket> getHelpDeskTickets(ToolContext toolContext) {
    String username = (String) toolContext.getContext().get("username");
    logger.info("--------------------------- inside HelpDeskTool.getHelpDeskTickets for username {} ", username);
    return helpDeskService.getTicketsByUsername(username);
  }
}
