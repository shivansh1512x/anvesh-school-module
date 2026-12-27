package com.anvesh.service;

import com.anvesh.dto.studentjoinrequestresponse;
import com.anvesh.entity.school;
import com.anvesh.entity.studentjoinrequest;
import com.anvesh.entity.user;
import com.anvesh.repository.schoolrepo;
import com.anvesh.repository.studentjoinrequestrepo;
import com.anvesh.repository.userrpo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class studentjoinrequestservice {
    private final studentjoinrequestrepo requestRepo;
    private final userrpo userRepo;
    private final schoolrepo schoolRepo;
    private final notificationservice notificationService;

    public studentjoinrequestservice(studentjoinrequestrepo requestRepo,
                                     userrpo userRepo,
                                     schoolrepo schoolRepo,
                                     notificationservice notificationService) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.schoolRepo = schoolRepo;
        this.notificationService = notificationService;
    }

    @Transactional
    public studentjoinrequestresponse submitRequest(String email, String schoolCode) {
        user student = findUser(email);
        if (!"USER".equalsIgnoreCase(student.getRole())) {
            throw new IllegalArgumentException("Only USER accounts can request a school connection");
        }
        if (!student.isEnabled() || !student.isEmailVerified()) {
            throw new IllegalArgumentException("Verify your email before requesting a school connection");
        }
        if (student.getSchool() != null) {
            throw new IllegalArgumentException("This account is already connected to a school");
        }
        if (requestRepo.existsByRequester_UserIdAndStatus(student.getUserId(), "PENDING")) {
            throw new IllegalArgumentException("You already have a pending school request");
        }

        school targetSchool = schoolRepo.findBySchoolCode(schoolCode.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Invalid school code"));
        if (targetSchool.getStatus() != null && !"APPROVED".equalsIgnoreCase(targetSchool.getStatus())) {
            throw new IllegalArgumentException("This school is not accepting join requests");
        }

        studentjoinrequest request = new studentjoinrequest();
        request.setRequester(student);
        request.setSchool(targetSchool);
        request.setStatus("PENDING");
        studentjoinrequest saved = requestRepo.save(request);

        notificationService.createNotification(
                student.getUserId(), "SCHOOL_JOIN_REQUEST", "School request submitted",
                "Your request to join " + targetSchool.getSchoolName() + " is pending approval.",
                "STUDENT_JOIN_REQUEST", saved.getRequestId());
        for (user schoolAdmin : userRepo.findAllBySchool_SchoolIdAndRole(
                targetSchool.getSchoolId(), "SCHOOL_ADMIN")) {
            notificationService.createNotification(
                    schoolAdmin.getUserId(), "SCHOOL_JOIN_REQUEST_RECEIVED",
                    "New student join request",
                    student.getFullName() + " has requested to join " + targetSchool.getSchoolName() + ".",
                    "STUDENT_JOIN_REQUEST", saved.getRequestId());
        }
        return new studentjoinrequestresponse(saved);
    }

    @Transactional(readOnly = true)
    public List<studentjoinrequestresponse> getMyRequests(String email) {
        user student = findUser(email);
        return requestRepo.findAllByRequester_UserIdOrderByRequestedAtDesc(student.getUserId())
                .stream().map(studentjoinrequestresponse::new).toList();
    }

    @Transactional(readOnly = true)
    public List<studentjoinrequestresponse> getPendingForSchoolAdmin(String email) {
        user admin = findSchoolAdmin(email);
        return requestRepo.findAllBySchool_SchoolIdAndStatusOrderByRequestedAtAsc(
                        admin.getSchool().getSchoolId(), "PENDING")
                .stream().map(studentjoinrequestresponse::new).toList();
    }

    @Transactional(readOnly = true)
    public List<studentjoinrequestresponse> getRequestHistoryForSchoolAdmin(String email) {
        user admin = findSchoolAdmin(email);
        return requestRepo.findAllBySchool_SchoolIdOrderByRequestedAtDesc(
                        admin.getSchool().getSchoolId())
                .stream().map(studentjoinrequestresponse::new).toList();
    }

    @Transactional
    public studentjoinrequestresponse reviewRequest(String email, Long requestId, boolean approve) {
        user admin = findSchoolAdmin(email);
        Long schoolId = admin.getSchool().getSchoolId();
        studentjoinrequest request = requestRepo
                .findByRequestIdAndSchool_SchoolIdAndStatus(requestId, schoolId, "PENDING")
                .orElseThrow(() -> new IllegalArgumentException("Pending request not found for your school"));

        user student = request.getRequester();
        if (approve) {
            if (student.getSchool() != null && !student.getSchool().getSchoolId().equals(schoolId)) {
                throw new IllegalArgumentException("Student is already connected to another school");
            }
            student.setSchool(request.getSchool());
            userRepo.save(student);
            request.setStatus("APPROVED");
        } else {
            request.setStatus("REJECTED");
        }
        request.setReviewedBy(admin);
        request.setReviewedAt(LocalDateTime.now());
        studentjoinrequest saved = requestRepo.save(request);

        notificationService.createNotification(
                student.getUserId(), "SCHOOL_JOIN_" + request.getStatus(),
                approve ? "School request approved" : "School request declined",
                approve ? "Your request to join " + request.getSchool().getSchoolName() + " was approved."
                        : "Your request to join " + request.getSchool().getSchoolName() + " was declined.",
                "STUDENT_JOIN_REQUEST", saved.getRequestId());
        return new studentjoinrequestresponse(saved);
    }

    @Transactional
    public String getSchoolCode(String email) {
        user admin = findSchoolAdmin(email);
        school ownedSchool = admin.getSchool();
        String code = ownedSchool.getSchoolCode();
        if (code == null || code.isBlank()) {
            java.security.SecureRandom random = new java.security.SecureRandom();
            do {
                code = "ANV" + String.format(Locale.ROOT, "%08d", random.nextInt(100_000_000));
            } while (schoolRepo.existsBySchoolCode(code));
            ownedSchool.setSchoolCode(code);
            schoolRepo.save(ownedSchool);
        }
        return code;
    }

    private user findUser(String email) {
        return userRepo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));
    }

    private user findSchoolAdmin(String email) {
        user admin = findUser(email);
        if (!"SCHOOL_ADMIN".equalsIgnoreCase(admin.getRole())
                || admin.getSchool() == null
                || !admin.isEnabled()
                || !admin.isEmailVerified()) {
            throw new IllegalArgumentException("A verified school administrator account is required");
        }
        if (admin.getSchool().getStatus() != null
                && !"APPROVED".equalsIgnoreCase(admin.getSchool().getStatus())) {
            throw new IllegalArgumentException("Your school registration is not approved yet");
        }
        return admin;
    }
}
