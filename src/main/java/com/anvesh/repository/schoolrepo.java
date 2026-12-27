package com.anvesh.repository;

import com.anvesh.entity.school;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

    public interface schoolrepo extends JpaRepository<school, Long>{

    java.util.Optional<school> findBySchoolCode(String schoolCode);
    boolean existsBySchoolCode(String schoolCode);
    }

