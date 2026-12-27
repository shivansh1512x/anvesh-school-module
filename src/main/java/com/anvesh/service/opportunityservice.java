package com.anvesh.service;

import com.anvesh.dto.opportunityrequest;
import com.anvesh.dto.opportunityresponse;
import com.anvesh.entity.opportunity;
import com.anvesh.repository.opportunityrepo;
import com.anvesh.repository.opportunitydocumentrepo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class opportunityservice {

    private final opportunityrepo opportunityrepo;
    private final opportunitydocumentrepo documentrepo;

    public opportunityservice(opportunityrepo opportunityrepo,
                              opportunitydocumentrepo documentrepo) {
        this.opportunityrepo = opportunityrepo;
        this.documentrepo = documentrepo;
    }

    public opportunityresponse createOpportunity(opportunityrequest request) {

        opportunity opportunity = new opportunity();

        opportunity.setTitle(request.getTitle());
        opportunity.setDescription(request.getDescription());
        opportunity.setCategory(request.getCategory());
        opportunity.setApplicationDeadline(request.getApplicationDeadline());
        opportunity.setStatus("DRAFT");

        return toResponse(opportunityrepo.save(opportunity));
    }

    public List<opportunityresponse> getAllOpportunities() {
        return opportunityrepo.findAllByStatus("PUBLISHED")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<opportunityresponse> getAllOpportunitiesForAdmin() {
        return opportunityrepo.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public opportunityresponse getOpportunity(Long id) {
        opportunity existing = opportunityrepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        if (!"PUBLISHED".equals(existing.getStatus())) {
            throw new IllegalArgumentException("Opportunity not found");
        }
        return toResponse(existing);
    }

    public opportunityresponse getOpportunityForAdmin(Long id) {
        opportunity existing = opportunityrepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        return toResponse(existing);
    }

    public opportunityresponse updateOpportunity(
            Long id, opportunityrequest request) {

        opportunity existing = opportunityrepo.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Opportunity not found"));

        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        existing.setCategory(request.getCategory());
        existing.setApplicationDeadline(request.getApplicationDeadline());

        return toResponse(opportunityrepo.save(existing));
    }



    private opportunityresponse toResponse(opportunity opportunity) {
        return new opportunityresponse(
                opportunity.getOpportunityId(),
                opportunity.getTitle(),
                opportunity.getDescription(),
                opportunity.getCategory(),
                opportunity.getApplicationDeadline(),
                opportunity.getCreatedAt(),
                opportunity.getStatus()
        );
    }

    @Transactional
    public void deleteOpportunity(Long id) {
        opportunity existing = opportunityrepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        documentrepo.deleteAllByOpportunity_OpportunityId(id);
        opportunityrepo.delete(existing);
    }

    public opportunityresponse publishOpportunity(Long id) {
        opportunity existing = opportunityrepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Opportunity not found"));

        if (!"DRAFT".equals(existing.getStatus())) {
            throw new IllegalStateException(
                    "Only draft opportunities can be published");
        }

        if (!existing.getApplicationDeadline().isAfter(
                java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Application deadline must be in the future");
        }

        existing.setStatus("PUBLISHED");

        return toResponse(opportunityrepo.save(existing));
    }

    public opportunityresponse closeOpportunity(Long id) {
        opportunity existing = opportunityrepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Opportunity not found"));

        if (!"PUBLISHED".equals(existing.getStatus())) {
            throw new IllegalStateException(
                    "Only published opportunities can be closed");
        }

        existing.setStatus("CLOSED");

        return toResponse(opportunityrepo.save(existing));
    }

    public List<opportunityresponse> getOpportunitiesByCategory(
            String category) {

        return opportunityrepo
                .findAllByCategoryIgnoreCaseAndStatus(category, "PUBLISHED")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<opportunityresponse> searchPublishedOpportunities(
            String keyword) {

        return opportunityrepo
                .findAllByTitleContainingIgnoreCaseAndStatus(
                        keyword.trim(), "PUBLISHED")
                .stream()
                .map(this::toResponse)
                .toList();
    }

}