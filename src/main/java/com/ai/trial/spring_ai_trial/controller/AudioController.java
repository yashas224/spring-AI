package com.ai.trial.spring_ai_trial.controller;

import com.ai.trial.spring_ai_trial.dto.TextRequest;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.audio.speech.SpeechModel;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.ai.openai.audio.speech.SpeechResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/audio")
public class AudioController {

  @Autowired
  protected OpenAiAudioTranscriptionModel transcriptionModel;

  @Autowired
  SpeechModel speechModel;

  @Autowired
  @Qualifier("chatMemoryClientJDBC")
  ChatClient chatClient;

  @GetMapping(value = "/transcribe", produces = MediaType.TEXT_PLAIN_VALUE)
  public String transcribe(@RequestParam("uploadedFile") MultipartFile file,
                           @RequestHeader("username") String username) {

    OpenAiAudioTranscriptionOptions transcriptionOptions = OpenAiAudioTranscriptionOptions.builder()
       .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.TEXT)
       .temperature(0f)
       .build();
    AudioTranscriptionPrompt transcriptionRequest = new AudioTranscriptionPrompt(file.getResource(),
       transcriptionOptions);

    return transcriptionModel.call(transcriptionRequest).getResult().getOutput();
  }

  @GetMapping(value = "/transcribe-and-text-chat", produces = MediaType.TEXT_PLAIN_VALUE)
  public String transcribeAndChat(@RequestParam("uploadedFile") MultipartFile file,
                                  @RequestHeader("username") String username) {

    OpenAiAudioTranscriptionOptions transcriptionOptions = OpenAiAudioTranscriptionOptions.builder()
       .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.TEXT)
       .temperature(0f)
       .build();
    AudioTranscriptionPrompt transcriptionRequest = new AudioTranscriptionPrompt(file.getResource(),
       transcriptionOptions);

    String audioToTextResponse = transcriptionModel.call(transcriptionRequest).getResult().getOutput();

    return chatClient
       .prompt()
       .user(audioToTextResponse)
       .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, username))
       .call()
       .content();
  }

  @GetMapping(value = "/text-to-speech", produces = "audio/mpeg")
  public ResponseEntity<byte[]> transcribe(@RequestBody TextRequest textRequest) {

    OpenAiAudioSpeechOptions speechOptions = OpenAiAudioSpeechOptions.builder()
       .model("tts-1")
       .voice(OpenAiAudioApi.SpeechRequest.Voice.ALLOY)
       .responseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3)
       .speed(1.0f)
       .build();

    SpeechPrompt speechPrompt = new SpeechPrompt(textRequest.text(), speechOptions);
    SpeechResponse response = speechModel.call(speechPrompt);
    byte[] audio = response.getResult().getOutput();
    return ResponseEntity.ok()
       .contentType(MediaType.parseMediaType("audio/mpeg"))
       .header("Content-Disposition", "attachment; filename=\"speech.mp3\"")
       .body(audio);
  }

  @GetMapping(value = "/transcribe-and-voice-chat", produces = "audio/mpeg")
  public ResponseEntity<byte[]> transcribeAndChatVoice(@RequestParam("uploadedFile") MultipartFile file,
                                                       @RequestHeader("username") String username) {

    // transcribe
    OpenAiAudioTranscriptionOptions transcriptionOptions = OpenAiAudioTranscriptionOptions.builder()
       .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.TEXT)
       .temperature(0f)
       .build();
    AudioTranscriptionPrompt transcriptionRequest = new AudioTranscriptionPrompt(file.getResource(),
       transcriptionOptions);

    String audioToTextResponse = transcriptionModel.call(transcriptionRequest).getResult().getOutput();

    // LLM response
    String LLMResponse = chatClient
       .prompt()
       .system("The user input is AI's response to a query. This text is then passed to a speech converter." +
          " Make sure the Response generated is well structured so that it can be converted  to speech  ")
       .user(audioToTextResponse)
       .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, username))
       .call()
       .content();

    // text to speech
    OpenAiAudioSpeechOptions speechOptions = OpenAiAudioSpeechOptions.builder()
       .model("tts-1")
       .voice(OpenAiAudioApi.SpeechRequest.Voice.ALLOY)
       .responseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3)
       .speed(1.0f)
       .build();

    SpeechPrompt speechPrompt = new SpeechPrompt(LLMResponse, speechOptions);
    SpeechResponse response = speechModel.call(speechPrompt);
    byte[] audio = response.getResult().getOutput();
    return ResponseEntity.ok()
       .contentType(MediaType.parseMediaType("audio/mpeg"))
       .header("Content-Disposition", "attachment; filename=\"speech.mp3\"")
       .body(audio);
  }
}
