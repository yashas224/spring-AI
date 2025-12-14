package com.ai.trial.spring_ai_trial.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/image")
public class ImageController {

  @Autowired
  @Qualifier("chatMemoryClientJDBC")
  ChatClient chatClient;

  @Autowired
  private ImageModel imageModel;

  @GetMapping(value = "/generate", produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<byte[]> getImage(@RequestParam String message) {
    ImagePrompt imagePrompt = new ImagePrompt(message);
    ImageResponse response = imageModel.call(imagePrompt);

    HttpHeaders headers = new HttpHeaders();
    headers.setLocation(URI.create(response.getResult().getOutput().getUrl()));
    headers.set("Cache-Control", "no-cache");
    return ResponseEntity.status(HttpStatus.FOUND).headers(headers).build();
  }
}
