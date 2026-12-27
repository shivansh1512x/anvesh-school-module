
package com.anvesh.controller;

import com.anvesh.dto.opportunitydocumentresponse;
import com.anvesh.entity.opportunitydocument;
import com.anvesh.service.opportunitydocumentservice;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class opportunitydocumentcontroller {

    private final opportunitydocumentservice documentservice;

    public opportunitydocumentcontroller(
            opportunitydocumentservice documentservice) {
        this.documentservice = documentservice;
    }

    @PostMapping(
            value = "/{id}/documents",
            consumes = "multipart/form-data")
    public ResponseEntity<opportunitydocumentresponse> uploadDocument(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        opportunitydocument document =
                documentservice.uploadDocument(id, file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new opportunitydocumentresponse(document));
    }

    @GetMapping("/{id}/documents")
    public ResponseEntity<List<opportunitydocumentresponse>> getDocuments(
            @PathVariable Long id) {

        List<opportunitydocumentresponse> documents =
                documentservice.getDocuments(id)
                        .stream()
                        .map(opportunitydocumentresponse::new)
                        .toList();

        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{id}/documents/{documentId}")
    public ResponseEntity<byte[]> viewDocument(
            @PathVariable Long id,
            @PathVariable Long documentId) {

        opportunitydocument document =
                documentservice.getDocument(id, documentId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename(document.getFileName())
                        .build());

        return new ResponseEntity<>(
                document.getFileData(),
                headers,
                HttpStatus.OK);
    }

    @GetMapping("/{id}/documents/{documentId}/download")
    public ResponseEntity<byte[]> downloadDocument(
            @PathVariable Long id,
            @PathVariable Long documentId) {

        opportunitydocument document =
                documentservice.getDocument(id, documentId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(document.getFileName())
                        .build());

        return new ResponseEntity<>(
                document.getFileData(),
                headers,
                HttpStatus.OK);
    }

    @DeleteMapping("/{id}/documents/{documentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocument(
            @PathVariable Long id,
            @PathVariable Long documentId) {

        documentservice.deleteDocument(id, documentId);
    }
}
