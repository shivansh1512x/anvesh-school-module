
package com.anvesh.service;

import com.anvesh.entity.opportunity;
import com.anvesh.entity.opportunitydocument;
import com.anvesh.repository.opportunitydocumentrepo;
import com.anvesh.repository.opportunityrepo;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class opportunitydocumentservice {

    private final opportunitydocumentrepo documentrepo;
    private final opportunityrepo opportunityrepo;

    public opportunitydocumentservice(
            opportunitydocumentrepo documentrepo,
            opportunityrepo opportunityrepo) {
        this.documentrepo = documentrepo;
        this.opportunityrepo = opportunityrepo;
    }

    public opportunitydocument uploadDocument(
            Long opportunityId,
            MultipartFile file) throws IOException {

        opportunity existingOpportunity =
                opportunityrepo.findById(opportunityId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Opportunity not found"));

        if (!"PUBLISHED".equals(existingOpportunity.getStatus())) {
            throw new IllegalStateException("Documents can be uploaded only for published opportunities");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("PDF file cannot be empty");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Only PDF files are allowed");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "PDF size cannot exceed 10 MB");
        }

        byte[] fileData = file.getBytes();

        if (fileData.length < 5
                || fileData[0] != '%'
                || fileData[1] != 'P'
                || fileData[2] != 'D'
                || fileData[3] != 'F'
                || fileData[4] != '-') {
            throw new IllegalArgumentException(
                    "Invalid PDF file");
        }

        opportunitydocument document =
                new opportunitydocument();

        document.setOpportunity(existingOpportunity);
        String originalName = file.getOriginalFilename();
        String safeName = originalName == null ? "document.pdf"
                : org.springframework.util.StringUtils.getFilename(originalName);
        if (safeName == null || safeName.isBlank()) {
            safeName = "document.pdf";
        }
        if (safeName.length() > 255) {
            safeName = safeName.substring(safeName.length() - 255);
        }
        document.setFileName(safeName);
        document.setContentType("application/pdf");
        document.setFileSize(file.getSize());
        document.setFileData(fileData);

        return documentrepo.save(document);
    }

    public List<opportunitydocument> getDocuments(Long opportunityId) {

        opportunity existingOpportunity =
                opportunityrepo.findById(opportunityId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Opportunity not found"));

        if (!"PUBLISHED".equals(existingOpportunity.getStatus())) {
            throw new IllegalStateException(
                    "Documents are available only for published opportunities");
        }

        return documentrepo.findAllByOpportunity_OpportunityId(opportunityId);
    }

    public opportunitydocument getDocument(
            Long opportunityId,
            Long documentId) {

        opportunity existingOpportunity =
                opportunityrepo.findById(opportunityId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Opportunity not found"));

        if (!"PUBLISHED".equals(existingOpportunity.getStatus())) {
            throw new IllegalStateException(
                    "Documents are available only for published opportunities");
        }

        opportunitydocument document =
                documentrepo.findById(documentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Document not found"));

        if (!document.getOpportunity().getOpportunityId()
                .equals(opportunityId)) {
            throw new IllegalArgumentException(
                    "Document does not belong to this opportunity");
        }

        return document;
    }

    public void deleteDocument(Long opportunityId, Long documentId) {

        opportunity existingOpportunity =
                opportunityrepo.findById(opportunityId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Opportunity not found"));

        opportunitydocument document =
                documentrepo.findById(documentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Document not found"));

        if (!document.getOpportunity().getOpportunityId()
                .equals(opportunityId)) {
            throw new IllegalArgumentException(
                    "Document does not belong to this opportunity");
        }

        documentrepo.delete(document);
    }
}
