
package com.anvesh.dto;

import com.anvesh.entity.opportunitydocument;
import java.time.LocalDateTime;

public class opportunitydocumentresponse {

    private Long documentId;
    private Long opportunityId;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private LocalDateTime uploadedAt;

    public opportunitydocumentresponse(
            opportunitydocument document) {

        this.documentId = document.getDocumentId();
        this.opportunityId =
                document.getOpportunity().getOpportunityId();
        this.fileName = document.getFileName();
        this.contentType = document.getContentType();
        this.fileSize = document.getFileSize();
        this.uploadedAt = document.getUploadedAt();
    }

    public Long getDocumentId() {
        return documentId;
    }

    public Long getOpportunityId() {
        return opportunityId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
