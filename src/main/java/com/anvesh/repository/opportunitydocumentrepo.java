
package com.anvesh.repository;

import com.anvesh.entity.opportunitydocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface opportunitydocumentrepo
        extends JpaRepository<opportunitydocument, Long> {

    List<opportunitydocument> findAllByOpportunity_OpportunityId(
            Long opportunityId);

    void deleteAllByOpportunity_OpportunityId(Long opportunityId);
}
