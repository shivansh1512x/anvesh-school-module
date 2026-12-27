
package com.anvesh.controller;

import com.anvesh.dto.opportunityrequest;
import com.anvesh.dto.opportunityresponse;
import com.anvesh.service.opportunityservice;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class opportunitycontroller {

    private final opportunityservice opportunityservice;

    public opportunitycontroller(opportunityservice opportunityservice) {
        this.opportunityservice = opportunityservice;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public opportunityresponse createOpportunity(
            @Valid @RequestBody opportunityrequest request) {
        return opportunityservice.createOpportunity(request);
    }

    @GetMapping
    public List<opportunityresponse> getAllOpportunities() {
        return opportunityservice.getAllOpportunities();
    }

    @GetMapping("/admin")
    public List<opportunityresponse> getAllOpportunitiesForAdmin() {
        return opportunityservice.getAllOpportunitiesForAdmin();
    }

    @GetMapping("/{id}")
    public opportunityresponse getOpportunity(@PathVariable Long id) {
        return opportunityservice.getOpportunity(id);
    }

    @GetMapping("/admin/{id}")
    public opportunityresponse getOpportunityForAdmin(@PathVariable Long id) {
        return opportunityservice.getOpportunityForAdmin(id);
    }

    @PutMapping("/{id}")
    public opportunityresponse updateOpportunity(
            @PathVariable Long id,
            @Valid @RequestBody opportunityrequest request) {

        return opportunityservice.updateOpportunity(id, request);
    }

    @GetMapping("/category/{category}")
    public List<opportunityresponse> getOpportunitiesByCategory(
            @PathVariable String category) {

        return opportunityservice.getOpportunitiesByCategory(category);
    }

    @GetMapping("/search")
    public List<opportunityresponse> searchOpportunities(
            @RequestParam String keyword) {

        return opportunityservice.searchPublishedOpportunities(keyword);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOpportunity(@PathVariable Long id) {
        opportunityservice.deleteOpportunity(id);
    }

    @PatchMapping("/{id}/publish")
    public opportunityresponse publishOpportunity(@PathVariable Long id) {
        return opportunityservice.publishOpportunity(id);
    }

    @PatchMapping("/{id}/close")
    public opportunityresponse closeOpportunity(@PathVariable Long id) {
        return opportunityservice.closeOpportunity(id);
    }
}
