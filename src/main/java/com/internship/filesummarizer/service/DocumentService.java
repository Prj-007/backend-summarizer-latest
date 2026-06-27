package com.internship.filesummarizer.service;

import com.internship.filesummarizer.model.DocumentMetadata;
import com.internship.filesummarizer.repository.DocumentRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.json.JSONArray;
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
import java.util.List;


import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository repository;

//     @Value("${cohere.api.key}")
// private String COHERE_API_KEY;

    // @Value("${openai.api.key}")
    // private String OPEN_API_KEY;

    // @Value("${gpt.model}")
    // private String gptModel;

    @Value("${gemini.api.key}")
private String geminiApiKey;

@Value("${gemini.model}")
private String geminiModel;


    private static final String UPLOAD_DIR = "uploads";

    public List<DocumentMetadata> getAllMetadata() {
        List<DocumentMetadata> res = repository.findAll();
        return res;
    }

    public DocumentMetadata getMetadataById(String id) {
        return repository.findById(id).orElseThrow();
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
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();

            File uploaded = new File(dir, file.getOriginalFilename());
            try (FileOutputStream fos = new FileOutputStream(uploaded)) {
                fos.write(file.getBytes());
            }

            DocumentMetadata doc = new DocumentMetadata();
            doc.setFileName(file.getOriginalFilename());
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
        DocumentMetadata doc = repository.findById(id).orElseThrow();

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

public String summarizeWithGemini(String id) {

    DocumentMetadata doc = repository.findById(id).orElseThrow();
    String text = doc.getExtractedText();

    HttpClient client = HttpClient.newHttpClient();

    String prompt = "Summarize the following text clearly:\n\n" + text;

    JSONObject part = new JSONObject().put("text", prompt);
    JSONArray parts = new JSONArray().put(part);

    JSONObject content = new JSONObject()
            .put("parts", parts);

    JSONArray contents = new JSONArray().put(content);

    JSONObject payload = new JSONObject()
            .put("contents", contents);

    

       

   String model = geminiModel;



HttpRequest request = HttpRequest.newBuilder()
    .uri(URI.create(
    "https://generativelanguage.googleapis.com/v1beta/models/"
    + model + ":generateContent?key=" + geminiApiKey))
    .header("Content-Type", "application/json")
    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
    .build();


    try {

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        String body = response.body();

        System.out.println("Gemini raw response:\n" + body);

        JSONObject json = new JSONObject(body);

        if (json.has("error")) {
            throw new RuntimeException(
                    "Gemini API Error: "
                            + json.getJSONObject("error").getString("message"));
        }

        String summary = json
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text");

        doc.setSummary(summary);
        repository.save(doc);

        return summary;

    } catch (Exception e) {
        throw new RuntimeException("Gemini summarization failed", e);
    }
}





//     public String summarizeWithCohere(String id) {
//         DocumentMetadata doc = repository.findById(id).orElseThrow();
//         String extractedText = doc.getExtractedText();

//         String apiKey = COHERE_API_KEY;
//         HttpClient client = HttpClient.newHttpClient();
//         String prompt = "Summarize the following text:\n\n" + extractedText;
//         JSONObject payload = new JSONObject()
//                 .put("model", "command-r-plus")
//                 .put("text", extractedText)
//                 .put("prompt", prompt)
//                 .put("format", "bullets")
// //                .put("max_tokens", 300)
//                 .put("temperature", 1);

//         HttpRequest request = HttpRequest.newBuilder()
//                 .uri(URI.create("https://api.cohere.ai/v1/summarize"))
//                 .header("Content-Type", "application/json")
//                 .header("Authorization", "Bearer " + apiKey)
//                 .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
//                 .build();
//         try {
//             HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
//             String responseBody = response.body();
//             System.out.println(responseBody);
//             JSONObject json = new JSONObject(responseBody);
//             if (json.has("summary")) {
//                 doc.setSummary(json.getString("summary"));
//                 repository.save(doc);
//                 return json.getString("summary");
//             } else if (json.has("message")) {
//                 throw new RuntimeException("Cohere API Error: " + json.getString("message"));
//             } else {
//                 throw new RuntimeException("No summary found in response.");
//             }
//         } catch (Exception e) {
//             throw new RuntimeException("Summarization failed", e);
//         }
//     }

}

