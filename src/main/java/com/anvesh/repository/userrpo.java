package com.anvesh.repository;

import com.anvesh.entity.user;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface userrpo extends JpaRepository<user, Long>{

    Optional<user> findByEmail(String email);
    boolean existsByEmail(String email);

    List<user> findAllBySchool_SchoolIdAndRole(
            Long schoolId, String role);

    Optional<user> findByUserIdAndSchool_SchoolIdAndRole(
            Long userId, Long schoolId, String role);

    boolean existsByRole(String role);

}
