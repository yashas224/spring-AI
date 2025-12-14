package com.ai.trial.spring_ai_trial.service;

import com.ai.trial.spring_ai_trial.entity.HelpDeskTicket;
import com.ai.trial.spring_ai_trial.model.TicketRequest;
import com.ai.trial.spring_ai_trial.repository.HelpDeskRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class HelpDeskService {

  private final HelpDeskRepository helpDeskRepository;

  public HelpDeskTicket createTicket(TicketRequest ticketInput, String username) {
    HelpDeskTicket ticket = HelpDeskTicket.builder()
       .issue(ticketInput.issue())
       .username(username)
       .status("OPEN")
       .createdAt(LocalDateTime.now())
       .eta(LocalDateTime.now().plusDays(7))
       .build();

    return helpDeskRepository.save(ticket);
  }

  public List<HelpDeskTicket> getTicketsByUsername(String username) {
    return helpDeskRepository.findByUsername(username);
  }
}
