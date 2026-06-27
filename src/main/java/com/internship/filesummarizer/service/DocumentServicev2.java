// package com.internship.filesummarizer.service;

// import com.internship.filesummarizer.model.DocumentMetadata;
// import com.internship.filesummarizer.repository.DocumentRepository;
// import org.apache.pdfbox.pdmodel.PDDocument;
// import org.apache.pdfbox.text.PDFTextStripper;

// import org.json.JSONArray;
// import org.json.JSONObject;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;
// import org.springframework.web.multipart.MultipartFile;

// import java.io.*;
// import java.net.URI;
// import java.net.http.HttpClient;
// import java.net.http.HttpRequest;
// import java.net.http.HttpResponse;
// import java.nio.file.Files;
// import java.nio.file.Path;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.regex.Pattern;


// public class DocumentService {

//     @Autowired
//     private DocumentRepository repository;

// //     @Value("${cohere.api.key}")
// // private String COHERE_API_KEY;

//     // @Value("${openai.api.key}")
//     // private String OPEN_API_KEY;

//     // @Value("${gpt.model}")
//     // private String gptModel;

//     @Value("${gemini.api.key}")
//     private String geminiApiKey;

//     @Value("${gemini.model}")
//     private String geminiModel;


//     private static final String UPLOAD_DIR = "uploads";
//     private static final int MAX_DIRECT_SUMMARY_CHARS = 12000;
//     private static final int MAX_CHUNK_CHARS = 9000;

//     private static final Pattern EMAIL_PATTERN =
//             Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b");
//     private static final Pattern PHONE_PATTERN =
//             Pattern.compile("(?<!\\d)(?:\\+?\\d{1,3}[\\s-]?)?(?:\\(?\\d{3,5}\\)?[\\s-]?)?\\d{3,5}[\\s-]?\\d{4}(?!\\d)");
//     private static final Pattern CREDIT_CARD_PATTERN =
//             Pattern.compile("\\b(?:\\d[ -]*?){13,16}\\b");
//     private static final Pattern AADHAAR_PATTERN =
//             Pattern.compile("\\b\\d{4}[ -]?\\d{4}[ -]?\\d{4}\\b");
//     private static final Pattern PAN_PATTERN =
//             Pattern.compile("\\b[A-Z]{5}[0-9]{4}[A-Z]\\b");
//     private static final Pattern SSN_PATTERN =
//             Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b");
//     private static final Pattern SECRET_PATTERN =
//             Pattern.compile("(?i)\\b(api[_-]?key|secret|token|password|passwd)\\b\\s*[:=]\\s*['\\\"]?[^\\s,'\\\"]+");

//     public List<DocumentMetadata> getAllMetadata() {
//         List<DocumentMetadata> res = repository.findAll();
//         return res;
//     }

//     public DocumentMetadata getMetadataById(String id) {
//         return repository.findById(id).orElseThrow();
//     }

//     public void deleteMetadata(String id) {
//         repository.deleteById(id);
//     }

//     public DocumentMetadata updateMetadata(String id, DocumentMetadata updated) {
//         DocumentMetadata meta = getMetadataById(id);
//         meta.setFileName(updated.getFileName());
//         meta.setExtractedText(updated.getExtractedText());
//         meta.setSummary(updated.getSummary());
//         return repository.save(meta);
//     }

//     // File handling
//     // exception handling - runtime and compile time
//     public String saveDocument(MultipartFile file) {
//         try {
//             File dir = new File(UPLOAD_DIR);
//             if (!dir.exists()) dir.mkdirs();

//             File uploaded = new File(dir, file.getOriginalFilename());
//             try (FileOutputStream fos = new FileOutputStream(uploaded)) {
//                 fos.write(file.getBytes());
//             }

//             DocumentMetadata doc = new DocumentMetadata();
//             doc.setFileName(file.getOriginalFilename());
//             doc.setFilePath(uploaded.getAbsolutePath());

//             return repository.save(doc).getId();
//         } catch (IOException e) {
//             throw new RuntimeException("Upload failed", e);
//         } finally {

//         }
//     }

// //    public String extractText(String id) {
// //        DocumentMetadata doc = repository.findById(id).orElseThrow();
// //        // try with resources
// //        try (PDDocument pdf = PDDocument.load(new File(doc.getFilePath()))) {
// //            String text = new PDFTextStripper().getText(pdf);
// //            doc.setExtractedText(text);
// //            repository.save(doc);
// //            return text;
// //        } catch (IOException e) {
// //            throw new RuntimeException("Extraction failed", e);
// //        }
// //    }


//     public String extractText(String id) {
//         DocumentMetadata doc = repository.findById(id).orElseThrow();

//         String filePath = doc.getFilePath();
//         String text;

//         if (filePath.toLowerCase().endsWith(".pdf")) {
//             // Handle PDF file
//             try (PDDocument pdf = PDDocument.load(new File(filePath))) {
//                 text = new PDFTextStripper().getText(pdf);
//             } catch (IOException e) {
//                 throw new RuntimeException("PDF extraction failed", e);
//             }
//         } else if (filePath.toLowerCase().endsWith(".txt")) {
//             // Handle TXT file
//             try {
//                 text = Files.readString(Path.of(filePath));
//             } catch (IOException e) {
//                 throw new RuntimeException("TXT extraction failed", e);
//             }
//         } else {
//             throw new UnsupportedOperationException("Unsupported file type: " + filePath);
//         }

//         // Save extracted text
//         doc.setExtractedText(text);
//         repository.save(doc);

//         return text;
//     }


// //    public String summarizeDocument(String id) {
// //        DocumentMetadata doc = repository.findById(id).orElseThrow();
// //        String summary = summarizeText(doc.getExtractedText());
// //        doc.setSummary(summary);
// //        repository.save(doc);
// //        return summary;
// //    }
// //
// //    private String summarizeText(String text) {
// //        HttpClient client = HttpClient.newHttpClient();
// //        String combinedPrompt =
// //                "Summarize the following text. "
// //                        + "If the text appears to be a software security scan report (for example, a Checkmarx report or similar), then extract and present all key metrics, risk scores, vulnerability data, severity levels, license risks, and package counts. "
// //                        + "Present the output as a clear numbered list, focusing on quantitative data and actionable information. "
// //                        + "If it is not a security report, then summarize the text normally in a concise paragraph or a bullet point list as appropriate:\n\n"
// //                        + text;
// //
// //        JSONObject message = new JSONObject()
// //                .put("role", "user")
// //                .put("content", combinedPrompt);
// //
// //        JSONArray messages = new JSONArray().put(message);
// //
// //        JSONObject payload = new JSONObject()
// //                .put("model", gptModel)
// //                .put("messages", messages)
// //                .put("temperature", 0.5);
// //
// //        HttpRequest request = HttpRequest.newBuilder()
// //                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
// //                .header("Content-Type", "application/json")
// //                .header("Authorization", "Bearer " + OPEN_API_KEY)
// //                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
// //                .build();
// //
// //        try {
// //            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
// //            String responseBody = response.body();
// //            System.out.println("OpenAI API response: " + responseBody);
// //
// //            JSONObject json = new JSONObject(responseBody);
// //
// //            if (json.has("error")) {
// //                throw new RuntimeException("OpenAI API Error: " + json.getJSONObject("error").getString("message"));
// //            }
// //
// //            if (!json.has("choices")) {
// //                throw new RuntimeException("OpenAI API: 'choices' field missing in response.");
// //            }
// //
// //            return json.getJSONArray("choices")
// //                    .getJSONObject(0)
// //                    .getJSONObject("message")
// //                    .getString("content")
// //                    .trim();
// //        } catch (Exception e) {
// //            throw new RuntimeException("Summarization failed", e);
// //        }
// //    }

//     public String summarizeWithGemini(String id) {

//         DocumentMetadata doc = repository.findById(id).orElseThrow();
//         String text = doc.getExtractedText();

//         if (text == null || text.trim().isEmpty()) {
//             throw new RuntimeException("No extracted text found. Please extract text before summarizing.");
//         }

//         String maskedText = maskSensitiveData(text);
//         String summary;

//         if (maskedText.length() <= MAX_DIRECT_SUMMARY_CHARS) {
//             summary = generateGeminiContent(buildSummaryPrompt(maskedText, false));
//         } else {
//             summary = summarizeLargeDocument(maskedText);
//         }

//         doc.setSummary(summary);
//         repository.save(doc);

//         return summary;
//     }

//     private String summarizeLargeDocument(String maskedText) {
//         List<String> chunks = splitIntoChunks(maskedText);
//         List<String> chunkSummaries = new ArrayList<>();

//         for (int i = 0; i < chunks.size(); i++) {
//             String chunkPrompt = buildChunkSummaryPrompt(chunks.get(i), i + 1, chunks.size());
//             chunkSummaries.add(generateGeminiContent(chunkPrompt));
//         }

//         String combinedChunkSummaries = String.join("\n\n", chunkSummaries);
//         return generateGeminiContent(buildSummaryPrompt(combinedChunkSummaries, true));
//     }

//     private String generateGeminiContent(String prompt) {
//         HttpClient client = HttpClient.newHttpClient();

//         JSONObject part = new JSONObject().put("text", prompt);
//         JSONArray parts = new JSONArray().put(part);

//         JSONObject content = new JSONObject()
//                 .put("parts", parts);

//         JSONArray contents = new JSONArray().put(content);

//         JSONObject generationConfig = new JSONObject()
//                 .put("temperature", 0.2)
//                 .put("topP", 0.8)
//                 .put("maxOutputTokens", 1200);

//         JSONObject payload = new JSONObject()
//                 .put("contents", contents)
//                 .put("generationConfig", generationConfig);

//         HttpRequest request = HttpRequest.newBuilder()
//                 .uri(URI.create(
//                         "https://generativelanguage.googleapis.com/v1beta/models/"
//                                 + geminiModel + ":generateContent?key=" + geminiApiKey))
//                 .header("Content-Type", "application/json")
//                 .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
//                 .build();

//         try {
//             HttpResponse<String> response =
//                     client.send(request, HttpResponse.BodyHandlers.ofString());

//             JSONObject json = new JSONObject(response.body());

//             if (json.has("error")) {
//                 throw new RuntimeException(
//                         "Gemini API Error: "
//                                 + json.getJSONObject("error").getString("message"));
//             }

//             return json
//                     .getJSONArray("candidates")
//                     .getJSONObject(0)
//                     .getJSONObject("content")
//                     .getJSONArray("parts")
//                     .getJSONObject(0)
//                     .getString("text")
//                     .trim();

//         } catch (Exception e) {
//             throw new RuntimeException("Gemini summarization failed", e);
//         }
//     }

//     private String buildSummaryPrompt(String text, boolean isMergedSummary) {
//         String inputDescription = isMergedSummary
//                 ? "The input below is made from partial summaries of a large document."
//                 : "The input below is extracted from an uploaded document.";

//         return "You are the summarization engine inside a document-processing application, not a general chat assistant.\n"
//                 + inputDescription + "\n\n"
//                 + "Follow these rules:\n"
//                 + "1. Use only the provided document content. Do not add facts that are not present.\n"
//                 + "2. Treat masked values such as [EMAIL_REDACTED], [PHONE_REDACTED], [SECRET_REDACTED], and similar placeholders as confidential data. Do not try to infer or recreate them.\n"
//                 + "3. If the document does not contain enough information for a point, write 'Not mentioned in the document'.\n"
//                 + "4. Keep the summary consistent, professional, and easy to scan.\n"
//                 + "5. Prefer concrete facts, decisions, risks, dates, action items, and numbers over generic wording.\n\n"
//                 + "Return the answer in this exact structure:\n"
//                 + "Executive Summary:\n"
//                 + "- 3 to 5 bullet points.\n\n"
//                 + "Key Details:\n"
//                 + "- Important facts, metrics, decisions, or requirements.\n\n"
//                 + "Risks or Concerns:\n"
//                 + "- Mention risks, gaps, sensitive-data placeholders, or unclear areas if present.\n\n"
//                 + "Action Items:\n"
//                 + "- List practical next steps, or write 'Not mentioned in the document'.\n\n"
//                 + "Why this app is useful beyond using ChatGPT directly:\n"
//                 + "- Explain in 3 to 5 bullets using these product capabilities when relevant: file upload workflow, stored document metadata, sensitive data masking before AI processing, controlled prompt engineering, guardrails against unsupported answers, and chunked processing for larger documents.\n\n"
//                 + "Document content:\n"
//                 + text;
//     }

//     private String buildChunkSummaryPrompt(String text, int chunkNumber, int totalChunks) {
//         return "Summarize chunk " + chunkNumber + " of " + totalChunks + " from a larger document.\n"
//                 + "Rules:\n"
//                 + "1. Use only this chunk.\n"
//                 + "2. Preserve important facts, dates, numbers, decisions, risks, and action items.\n"
//                 + "3. Do not infer masked sensitive values.\n"
//                 + "4. Keep the result compact so it can be merged into a final document summary.\n\n"
//                 + "Chunk content:\n"
//                 + text;
//     }

//     private String maskSensitiveData(String text) {
//         String masked = text;
//         masked = SECRET_PATTERN.matcher(masked).replaceAll("$1=[SECRET_REDACTED]");
//         masked = EMAIL_PATTERN.matcher(masked).replaceAll("[EMAIL_REDACTED]");
//         masked = AADHAAR_PATTERN.matcher(masked).replaceAll("[AADHAAR_REDACTED]");
//         masked = PAN_PATTERN.matcher(masked).replaceAll("[PAN_REDACTED]");
//         masked = SSN_PATTERN.matcher(masked).replaceAll("[SSN_REDACTED]");
//         masked = CREDIT_CARD_PATTERN.matcher(masked).replaceAll("[CARD_REDACTED]");
//         masked = PHONE_PATTERN.matcher(masked).replaceAll("[PHONE_REDACTED]");
//         return masked;
//     }

//     private List<String> splitIntoChunks(String text) {
//         List<String> chunks = new ArrayList<>();
//         int start = 0;

//         while (start < text.length()) {
//             int end = Math.min(start + MAX_CHUNK_CHARS, text.length());

//             if (end < text.length()) {
//                 int paragraphBreak = text.lastIndexOf("\n\n", end);
//                 int sentenceBreak = text.lastIndexOf(". ", end);

//                 if (paragraphBreak > start + MAX_CHUNK_CHARS / 2) {
//                     end = paragraphBreak + 2;
//                 } else if (sentenceBreak > start + MAX_CHUNK_CHARS / 2) {
//                     end = sentenceBreak + 2;
//                 }
//             }

//             chunks.add(text.substring(start, end).trim());
//             start = end;
//         }

//         return chunks;
//     }





// //     public String summarizeWithCohere(String id) {
// //         DocumentMetadata doc = repository.findById(id).orElseThrow();
// //         String extractedText = doc.getExtractedText();

// //         String apiKey = COHERE_API_KEY;
// //         HttpClient client = HttpClient.newHttpClient();
// //         String prompt = "Summarize the following text:\n\n" + extractedText;
// //         JSONObject payload = new JSONObject()
// //                 .put("model", "command-r-plus")
// //                 .put("text", extractedText)
// //                 .put("prompt", prompt)
// //                 .put("format", "bullets")
// // //                .put("max_tokens", 300)
// //                 .put("temperature", 1);

// //         HttpRequest request = HttpRequest.newBuilder()
// //                 .uri(URI.create("https://api.cohere.ai/v1/summarize"))
// //                 .header("Content-Type", "application/json")
// //                 .header("Authorization", "Bearer " + apiKey)
// //                 .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
// //                 .build();
// //         try {
// //             HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
// //             String responseBody = response.body();
// //             System.out.println(responseBody);
// //             JSONObject json = new JSONObject(responseBody);
// //             if (json.has("summary")) {
// //                 doc.setSummary(json.getString("summary"));
// //                 repository.save(doc);
// //                 return json.getString("summary");
// //             } else if (json.has("message")) {
// //                 throw new RuntimeException("Cohere API Error: " + json.getString("message"));
// //             } else {
// //                 throw new RuntimeException("No summary found in response.");
// //             }
// //         } catch (Exception e) {
// //             throw new RuntimeException("Summarization failed", e);
// //         }
// //     }

// }