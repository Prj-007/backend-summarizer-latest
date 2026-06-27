package com.internship.filesummarizer.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentMetadata {

    private String id;
    private String fileName;
    private String filePath;
    private String extractedText;
    private String summary;

}
