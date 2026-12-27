package com.anvesh.repository;

import com.anvesh.entity.opportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface opportunityrepo extends JpaRepository<opportunity, Long> {

    List<opportunity> findAllByStatus(String status);

    List<opportunity> findAllByCategoryIgnoreCaseAndStatus(
            String category, String status);

    List<opportunity> findAllByCategoryIgnoreCase(String category);

    List<opportunity> findAllByTitleContainingIgnoreCaseAndStatus(
            String title, String status);

}