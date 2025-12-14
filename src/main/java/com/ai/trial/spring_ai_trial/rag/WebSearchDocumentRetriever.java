package com.ai.trial.spring_ai_trial.rag;

import com.ai.trial.spring_ai_trial.model.WebSearchRequest;
import com.ai.trial.spring_ai_trial.model.WebSearchResponse;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;

@Component
public class WebSearchDocumentRetriever implements DocumentRetriever {

  Logger logger = LoggerFactory.getLogger(WebSearchDocumentRetriever.class.getName());
  WebClient webClient;

  @Value("${TAVILY-API-KEY}")
  private String tavilyApiKey;

  @Value("${TAVILY-API}")
  private String tavilyApi;

  @Autowired
  WebClient.Builder webClientBuilder;

  @PostConstruct
  public void init() {
    webClient = webClientBuilder
       .baseUrl(tavilyApi)
       .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ".concat(tavilyApiKey))
       .build();
  }

  @Override
  public List<Document> retrieve(Query query) {
    String queryString = query.text();
    logger.info("Searching Web {}", queryString);
    WebSearchRequest webSearchRequest = new WebSearchRequest(queryString, "advanced", 5);
    WebSearchResponse response = webClient.post()
       .bodyValue(webSearchRequest)
       .retrieve()
       .bodyToMono(WebSearchResponse.class)
       .block();
    if(response.results().isEmpty()) {
      logger.info("No Result from  WebSearch ");
      return Collections.emptyList();
    }

    logger.info("Result from  WebSearch {}", response);

    return response.results().stream().map(res ->
          Document.builder()
             .metadata("title", res.title())
             .metadata("url", res.url())
             .text(res.content())
             .score(res.score())
             .build())
       .toList();
  }
}
