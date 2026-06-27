package com.internship.filesummarizer.service;

import com.internship.filesummarizer.model.DocumentMetadata;
import com.internship.filesummarizer.repository.DocumentRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository repository;

    @Value("${cohere.api.key:}")
    private String cohereApiKey;

    @Value("${openai.api.key:}")
    private String openApiKey;

    private static final String UPLOAD_DIR = "uploads";

    public List<DocumentMetadata> getAllMetadata() {
        List<DocumentMetadata> res = repository.findAll();
        return res;
    }

    public DocumentMetadata getMetadataById(String id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
    }

    public void deleteMetadata(String id) {
        repository.deleteById(id);
    }

    public DocumentMetadata updateMetadata(String id, DocumentMetadata updated) {
        DocumentMetadata meta = getMetadataById(id);
        meta.setFileName(updated.getFileName());
        meta.setExtractedText(updated.getExtractedText());
        meta.setSummary(updated.getSummary());
        return repository.save(meta);
    }

    // File handling
    // exception handling - runtime and compile time
    public String saveDocument(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("File is required");
            }

            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();

            String originalName = file.getOriginalFilename() == null ? "document.txt" : file.getOriginalFilename();
            String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            File uploaded = new File(dir, UUID.randomUUID() + "_" + safeName);
            Files.copy(file.getInputStream(), uploaded.toPath(), StandardCopyOption.REPLACE_EXISTING);

            DocumentMetadata doc = new DocumentMetadata();
            doc.setFileName(originalName);
            doc.setFilePath(uploaded.getAbsolutePath());

            return repository.save(doc).getId();
        } catch (IOException e) {
            throw new RuntimeException("Upload failed", e);
        } finally {

        }
    }

//    public String extractText(String id) {
//        DocumentMetadata doc = repository.findById(id).orElseThrow();
//        // try with resources
//        try (PDDocument pdf = PDDocument.load(new File(doc.getFilePath()))) {
//            String text = new PDFTextStripper().getText(pdf);
//            doc.setExtractedText(text);
//            repository.save(doc);
//            return text;
//        } catch (IOException e) {
//            throw new RuntimeException("Extraction failed", e);
//        }
//    }


    public String extractText(String id) {
        DocumentMetadata doc = getMetadataById(id);

        String filePath = doc.getFilePath();
        String text;

        if (filePath.toLowerCase().endsWith(".pdf")) {
            // Handle PDF file
            try (PDDocument pdf = PDDocument.load(new File(filePath))) {
                text = new PDFTextStripper().getText(pdf);
            } catch (IOException e) {
                throw new RuntimeException("PDF extraction failed", e);
            }
        } else if (filePath.toLowerCase().endsWith(".txt")) {
            // Handle TXT file
            try {
                text = Files.readString(Path.of(filePath));
            } catch (IOException e) {
                throw new RuntimeException("TXT extraction failed", e);
            }
        } else {
            throw new UnsupportedOperationException("Unsupported file type: " + filePath);
        }

        // Save extracted text
        doc.setExtractedText(text);
        repository.save(doc);

        return text;
    }


//    public String summarizeDocument(String id) {
//        DocumentMetadata doc = repository.findById(id).orElseThrow();
//        String summary = summarizeText(doc.getExtractedText());
//        doc.setSummary(summary);
//        repository.save(doc);
//        return summary;
//    }
//
//    private String summarizeText(String text) {
//        HttpClient client = HttpClient.newHttpClient();
//        String combinedPrompt =
//                "Summarize the following text. "
//                        + "If the text appears to be a software security scan report (for example, a Checkmarx report or similar), then extract and present all key metrics, risk scores, vulnerability data, severity levels, license risks, and package counts. "
//                        + "Present the output as a clear numbered list, focusing on quantitative data and actionable information. "
//                        + "If it is not a security report, then summarize the text normally in a concise paragraph or a bullet point list as appropriate:\n\n"
//                        + text;
//
//        JSONObject message = new JSONObject()
//                .put("role", "user")
//                .put("content", combinedPrompt);
//
//        JSONArray messages = new JSONArray().put(message);
//
//        JSONObject payload = new JSONObject()
//                .put("model", gptModel)
//                .put("messages", messages)
//                .put("temperature", 0.5);
//
//        HttpRequest request = HttpRequest.newBuilder()
//                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
//                .header("Content-Type", "application/json")
//                .header("Authorization", "Bearer " + OPEN_API_KEY)
//                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
//                .build();
//
//        try {
//            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
//            String responseBody = response.body();
//            System.out.println("OpenAI API response: " + responseBody);
//
//            JSONObject json = new JSONObject(responseBody);
//
//            if (json.has("error")) {
//                throw new RuntimeException("OpenAI API Error: " + json.getJSONObject("error").getString("message"));
//            }
//
//            if (!json.has("choices")) {
//                throw new RuntimeException("OpenAI API: 'choices' field missing in response.");
//            }
//
//            return json.getJSONArray("choices")
//                    .getJSONObject(0)
//                    .getJSONObject("message")
//                    .getString("content")
//                    .trim();
//        } catch (Exception e) {
//            throw new RuntimeException("Summarization failed", e);
//        }
//    }

    public String summarizeWithCohere(String id) {
        DocumentMetadata doc = getMetadataById(id);
        String extractedText = doc.getExtractedText();

        if (extractedText == null || extractedText.isBlank()) {
            extractedText = extractText(id);
        }

        String apiKey = cohereApiKey == null || cohereApiKey.isBlank() ? openApiKey : cohereApiKey;
        if (apiKey == null || apiKey.isBlank()) {
            String summary = summarizeLocally(extractedText);
            doc.setSummary(summary);
            repository.save(doc);
            return summary;
        }

        HttpClient client = HttpClient.newHttpClient();
        String prompt = "Summarize the following text:\n\n" + extractedText;
        JSONObject payload = new JSONObject()
                .put("model", "command-r-plus")
                .put("text", extractedText)
                .put("prompt", prompt)
                .put("format", "bullets")
//                .put("max_tokens", 300)
                .put("temperature", 1);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.cohere.ai/v1/summarize"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String responseBody = response.body();
            System.out.println(responseBody);
            JSONObject json = new JSONObject(responseBody);
            if (json.has("summary")) {
                doc.setSummary(json.getString("summary"));
                repository.save(doc);
                return json.getString("summary");
            } else if (json.has("message")) {
                throw new RuntimeException("Cohere API Error: " + json.getString("message"));
            } else {
                throw new RuntimeException("No summary found in response.");
            }
        } catch (Exception e) {
            String summary = summarizeLocally(extractedText);
            doc.setSummary(summary);
            repository.save(doc);
            return summary;
        }
    }

    private String summarizeLocally(String text) {
        if (text == null || text.isBlank()) {
            return "No readable text was found in the document.";
        }

        String cleaned = text.replaceAll("\\s+", " ").trim();
        String[] sentences = cleaned.split("(?<=[.!?])\\s+");
        if (sentences.length <= 3) {
            return cleaned;
        }

        Set<String> stopWords = Set.of(
                "the", "and", "for", "with", "that", "this", "from", "are", "was", "were",
                "have", "has", "had", "you", "your", "but", "not", "can", "will", "about"
        );

        var frequencies = Arrays.stream(cleaned.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
                .filter(word -> word.length() > 3)
                .filter(word -> !stopWords.contains(word))
                .collect(Collectors.groupingBy(word -> word, Collectors.counting()));

        return Arrays.stream(sentences)
                .filter(sentence -> !sentence.isBlank())
                .sorted(Comparator.comparingLong((String sentence) -> scoreSentence(sentence, frequencies)).reversed())
                .limit(4)
                .collect(Collectors.toCollection(LinkedHashSet::new))
                .stream()
                .map(String::trim)
                .collect(Collectors.joining("\n\n"));
    }

    private long scoreSentence(String sentence, java.util.Map<String, Long> frequencies) {
        return Arrays.stream(sentence.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
                .mapToLong(word -> frequencies.getOrDefault(word, 0L))
                .sum();
    }

}
