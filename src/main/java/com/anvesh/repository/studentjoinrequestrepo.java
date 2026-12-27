package com.anvesh.repository;

import com.anvesh.entity.studentjoinrequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface studentjoinrequestrepo extends JpaRepository<studentjoinrequest, Long> {
    boolean existsByRequester_UserIdAndStatus(Long userId, String status);
    List<studentjoinrequest> findAllByRequester_UserIdOrderByRequestedAtDesc(Long userId);
    List<studentjoinrequest> findAllBySchool_SchoolIdAndStatusOrderByRequestedAtAsc(Long schoolId, String status);
    List<studentjoinrequest> findAllBySchool_SchoolIdOrderByRequestedAtDesc(Long schoolId);
    Optional<studentjoinrequest> findByRequestIdAndSchool_SchoolIdAndStatus(Long requestId, Long schoolId, String status);
}
