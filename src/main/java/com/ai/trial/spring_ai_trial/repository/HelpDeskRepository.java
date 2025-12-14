package com.ai.trial.spring_ai_trial.repository;

import com.ai.trial.spring_ai_trial.entity.HelpDeskTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HelpDeskRepository extends JpaRepository<HelpDeskTicket, Long> {

  List<HelpDeskTicket> findByUsername(String name);
}
