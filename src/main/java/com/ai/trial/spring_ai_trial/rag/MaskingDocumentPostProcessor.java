package com.ai.trial.spring_ai_trial.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 RAG post - retrieval  process
 */
@Component
public class MaskingDocumentPostProcessor implements DocumentPostProcessor {
  private static final String EMAIL_REGEX = "\\b([a-zA-Z0-9._%+-])([a-zA-Z0-9._%+-]*)([a-zA-Z0-9._%+-])@([a-zA-Z0-9.-]+)\\.com\\b";

  @Override
  public List<Document> process(Query query, List<Document> documents) {
    return documents.stream().map(doc -> doc.mutate().text(maskEmailInString(doc.getText())).build()).toList();
  }

  public static String maskEmailInString(String input) {
    Pattern pattern = Pattern.compile(EMAIL_REGEX);
    Matcher matcher = pattern.matcher(input);

    StringBuffer result = new StringBuffer();

    while(matcher.find()) {
      String firstChar = matcher.group(1);
      String middleChars = matcher.group(2);
      String lastChar = matcher.group(3);
      String domain = matcher.group(4);

      // Mask middle chars of local part with '*'
      String maskedMiddle = middleChars.replaceAll(".", "*");
      String maskedDomain = domain.replaceAll(".", "*");

      String maskedEmail = firstChar + maskedMiddle + lastChar + "@" + maskedDomain + ".com";

      matcher.appendReplacement(result, maskedEmail);
    }
    matcher.appendTail(result);
    return result.toString();
  }
}
