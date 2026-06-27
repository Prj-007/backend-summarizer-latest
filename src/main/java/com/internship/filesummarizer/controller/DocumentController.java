package com.internship.filesummarizer.controller;


import com.internship.filesummarizer.model.DocumentMetadata;
import com.internship.filesummarizer.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/document")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Document summarizer API is healthy");
    }

    @GetMapping("/metadata")
    public List<DocumentMetadata> getAllMetadata() {
        return documentService.getAllMetadata();
    }

    @GetMapping("/metadata/{id}")
    public ResponseEntity<DocumentMetadata> getMetadata(@PathVariable String id) {
        return ResponseEntity.ok(documentService.getMetadataById(id));
    }

    @PutMapping("/metadata/{id}")
    public ResponseEntity<DocumentMetadata> updateMetadata(
            @PathVariable String id,
            @RequestBody DocumentMetadata updated) {
        return ResponseEntity.ok(documentService.updateMetadata(id, updated));
    }

    @DeleteMapping("/metadata/{id}")
    public ResponseEntity<Void> deleteMetadata(@PathVariable String id) {
        documentService.deleteMetadata(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(documentService.saveDocument(file));
    }

    @PostMapping("/extract-text/{id}")
    public ResponseEntity<String> extractText(@PathVariable String id) {
        return ResponseEntity.ok(documentService.extractText(id));
    }

    @PostMapping("/summarize/{id}")
    public ResponseEntity<String> summarize(@PathVariable String id) {
//        return ResponseEntity.ok(documentService.summarizeDocument(id));
        return ResponseEntity.ok(documentService.summarizeWithCohere(id));
    }
}
