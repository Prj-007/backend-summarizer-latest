package com.internship.filesummarizer.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("documents")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentMetadata {

    @Id
    private String id;
    private String fileName;
    private String filePath;
    private String extractedText;
    private String summary;

}

