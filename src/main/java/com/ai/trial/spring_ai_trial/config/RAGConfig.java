package com.ai.trial.spring_ai_trial.config;

import com.ai.trial.spring_ai_trial.rag.MaskingDocumentPostProcessor;
import com.ai.trial.spring_ai_trial.rag.WebSearchDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RAGConfig {

  @Bean
  public RetrievalAugmentationAdvisor RAGAdvisor(VectorStore vectorStore, ChatClient.Builder chatClientBuilder
     , MaskingDocumentPostProcessor maskingDocumentPostProcessor) {
//    pre-retrieval
    QueryTransformer translationQueryTransformer = TranslationQueryTransformer.builder()
       .chatClientBuilder(chatClientBuilder.clone())
       .targetLanguage("english")
       .build();

    return RetrievalAugmentationAdvisor.builder()
       .queryTransformers(translationQueryTransformer)
       .documentRetriever(VectorStoreDocumentRetriever.builder()
          .similarityThreshold(0.5)
          .topK(3)
          .vectorStore(vectorStore)
          .build())
       .documentPostProcessors(maskingDocumentPostProcessor)
       .build();
  }

  @Bean("webSearchRag")
  public RetrievalAugmentationAdvisor WebSearchRag(WebSearchDocumentRetriever webSearchDocumentRetriever) {
    return RetrievalAugmentationAdvisor.builder()
       .documentRetriever(webSearchDocumentRetriever)
       .build();
  }
}
