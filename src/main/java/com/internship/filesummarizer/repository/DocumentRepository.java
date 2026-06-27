package com.internship.filesummarizer.repository;


import com.internship.filesummarizer.model.DocumentMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;

//OOPS concepts - interface - encapsulation, data hiding, abstraction
// Inheritance
////overriding and overloading
public interface DocumentRepository extends MongoRepository<DocumentMetadata, String> {
}

