package com.internship.filesummarizer.repository;

import com.internship.filesummarizer.model.DocumentMetadata;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class DocumentRepository {

    private final ConcurrentMap<String, DocumentMetadata> documents = new ConcurrentHashMap<>();

    public List<DocumentMetadata> findAll() {
        return new ArrayList<>(documents.values());
    }

    public Optional<DocumentMetadata> findById(String id) {
        return Optional.ofNullable(documents.get(id));
    }

    public DocumentMetadata save(DocumentMetadata document) {
        if (document.getId() == null || document.getId().isBlank()) {
            document.setId(UUID.randomUUID().toString());
        }
        documents.put(document.getId(), document);
        return document;
    }

    public void deleteById(String id) {
        documents.remove(id);
    }
}
