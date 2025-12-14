package com.ai.trial.spring_ai_trial.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WebSearchRequest(String query, @JsonProperty("search_depth") String searchDepth, @JsonProperty("max_results") int maxResults) {
}
