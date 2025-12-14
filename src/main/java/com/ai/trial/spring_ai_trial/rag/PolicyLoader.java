package com.ai.trial.spring_ai_trial.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PolicyLoader {

  @Autowired
  VectorStore vectorStore;
  private final Resource resource;

  public PolicyLoader(@Value("classpath:/test_HR_Policies.pdf")
                      Resource resource) {
    this.resource = resource;
  }

  @PostConstruct
  private void loadPolicyPDF() {
    List<Document> documentList = loadText();
    documentList = splitCustomized(documentList);
    vectorStore.add(documentList);
  }

  List<Document> loadText() {
    TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(this.resource);
    return tikaDocumentReader.read();
  }

  public List<Document> splitCustomized(List<Document> documents) {
    TokenTextSplitter splitter = new TokenTextSplitter(100, 400, 10, 5000, true);
    return splitter.split(documents);
  }
}
