package com.anvesh.service;

import com.anvesh.entity.school;
import com.anvesh.repository.schoolrepo;
import org.springframework.stereotype.Service;
import com.anvesh.dto.schoolregistrationrequest;
import com.anvesh.entity.user;
import com.anvesh.repository.userrpo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import com.anvesh.dto.schoolregistrationresponse;
import com.anvesh.dto.schoolreviewresponse;
import com.anvesh.service.emailoutboxservice;

import java.util.List;
@Service
public class schoolservice {

    private final userrpo userrpo;
    private final PasswordEncoder passwordEncoder;
    private final schoolrepo schoolrepo;
    private final emailverificationservice verificationservice;
    private final ApplicationEventPublisher eventPublisher;
    private final emailoutboxservice emailoutboxservice;
    private final notificationservice notificationservice;

    public schoolservice(schoolrepo schoolrepo, userrpo userrpo, PasswordEncoder passwordEncoder, emailverificationservice verificationservice, ApplicationEventPublisher eventPublisher, emailoutboxservice emailoutboxservice, notificationservice notificationservice){

        this.schoolrepo = schoolrepo;
        this.userrpo= userrpo;
        this.passwordEncoder=passwordEncoder;
        this.verificationservice=verificationservice;
        this.eventPublisher=eventPublisher;
        this.emailoutboxservice=emailoutboxservice;
        this.notificationservice=notificationservice;
    }

    public school registetSchool(school school){
        return schoolrepo.save(school);
    }

    @Transactional
    public schoolregistrationresponse registerSchool(schoolregistrationrequest request) {

        String adminEmail = request.getAdminEmail()
                .trim()
                .toLowerCase(java.util.Locale.ROOT);

        // Check duplicate admin email
        if (userrpo.existsByEmail(adminEmail)) {
            throw new IllegalArgumentException(
                    "This email is already registered");
        }

        // Create school
        school newSchool = new school();

        newSchool.setSchoolName(request.getSchoolName().trim());
        newSchool.setAddress(request.getAddress().trim());
        newSchool.setPhone(request.getPhone().trim());
        newSchool.setSchoolCode(generateUniqueSchoolCode());
        newSchool.setStatus("PENDING_APPROVAL");

        String schoolEmail = request.getSchoolEmail();

        newSchool.setEmail(
                schoolEmail == null || schoolEmail.isBlank()
                        ? null
                        : schoolEmail.trim().toLowerCase(
                        java.util.Locale.ROOT)
        );

        school savedSchool = schoolrepo.save(newSchool);

        // Create first School Admin
        user admin = new user();

        admin.setFullName(request.getAdminFullName().trim());
        admin.setEmail(adminEmail);
        admin.setPasswordHash(
                passwordEncoder.encode(request.getAdminPassword()));
        admin.setRole("SCHOOL_ADMIN");
        admin.setSchool(savedSchool);
        admin.setEmailVerified(false);

        user savedAdmin=userrpo.save(admin);

        String rawToken=verificationservice.generateToken(savedAdmin);
        emailoutboxservice.queueVerificationEmail(savedAdmin.getEmail(), rawToken);

        return new schoolregistrationresponse(
                savedSchool.getSchoolId(), savedSchool.getSchoolName(), "School registered successfully. Please verify your email."
        );
    }

    private String generateUniqueSchoolCode() {
        java.security.SecureRandom random = new java.security.SecureRandom();
        String code;
        do {
            int value = random.nextInt(100_000_000);
            code = "ANV" + String.format(java.util.Locale.ROOT, "%08d", value);
        } while (schoolrepo.existsBySchoolCode(code));
        return code;
    }

    @Transactional(readOnly = true)
    public List<schoolreviewresponse> getPendingSchoolRegistrations() {
        return schoolrepo.findAll().stream()
                .filter(item -> "PENDING_APPROVAL".equalsIgnoreCase(item.getStatus()))
                .map(schoolreviewresponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<schoolreviewresponse> getAllSchoolRegistrations() {
        return schoolrepo.findAll().stream()
                .map(schoolreviewresponse::new)
                .toList();
    }

    @Transactional
    public schoolreviewresponse approveSchool(Long schoolId) {
        school existing = schoolrepo.findById(schoolId)
                .orElseThrow(() -> new IllegalArgumentException("School not found"));
        if ("APPROVED".equalsIgnoreCase(existing.getStatus())) {
            throw new IllegalStateException("School is already approved");
        }
        if (!"PENDING_APPROVAL".equalsIgnoreCase(existing.getStatus())) {
            throw new IllegalStateException("Only pending school registrations can be approved");
        }
        user admin = userrpo.findAllBySchool_SchoolIdAndRole(existing.getSchoolId(), "SCHOOL_ADMIN")
                .stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("School Admin account not found"));
        if (!admin.isEnabled() || !admin.isEmailVerified()) {
            throw new IllegalStateException("School Admin must verify their email before school approval");
        }
        existing.setStatus("APPROVED");
        school saved = schoolrepo.save(existing);
        notificationservice.createNotification(admin.getUserId(), "SCHOOL_APPROVED",
                "School registration approved", "Your school " + saved.getSchoolName()
                        + " has been approved. You can now manage teachers and school join requests.",
                "SCHOOL", saved.getSchoolId());
        return new schoolreviewresponse(saved);
    }

    @Transactional
    public schoolreviewresponse rejectSchool(Long schoolId) {
        school existing = schoolrepo.findById(schoolId)
                .orElseThrow(() -> new IllegalArgumentException("School not found"));
        if (!"PENDING_APPROVAL".equalsIgnoreCase(existing.getStatus())) {
            throw new IllegalStateException("Only pending school registrations can be rejected");
        }
        existing.setStatus("REJECTED");
        school saved = schoolrepo.save(existing);
        user admin = userrpo.findAllBySchool_SchoolIdAndRole(saved.getSchoolId(), "SCHOOL_ADMIN")
                .stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("School Admin account not found"));
        notificationservice.createNotification(admin.getUserId(), "SCHOOL_REJECTED",
                "School registration not approved", "Your school registration for "
                        + saved.getSchoolName() + " was not approved. Please contact ANVESH support.",
                "SCHOOL", saved.getSchoolId());
        return new schoolreviewresponse(saved);
    }

    @Transactional(readOnly = true)
    public List<com.anvesh.dto.schooldirectoryresponse> getApprovedSchools() {
        return schoolrepo.findAll().stream()
                .filter(item -> item.getStatus() == null || "APPROVED".equalsIgnoreCase(item.getStatus()))
                .map(com.anvesh.dto.schooldirectoryresponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public com.anvesh.dto.schooldirectoryresponse getApprovedSchoolById(Long id) {
        school existing = schoolrepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("School not found"));
        if (existing.getStatus() != null && !"APPROVED".equalsIgnoreCase(existing.getStatus())) {
            throw new IllegalArgumentException("School is not available");
        }
        return new com.anvesh.dto.schooldirectoryresponse(existing);
    }
    @Transactional(readOnly = true)
    public com.anvesh.dto.schoolaccountstatusresponse getMySchoolStatus(String email) {
        user admin = userrpo.findByEmail(email.trim().toLowerCase(java.util.Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("School Admin account not found"));
        if (!"SCHOOL_ADMIN".equalsIgnoreCase(admin.getRole()) || admin.getSchool() == null) {
            throw new IllegalArgumentException("School Admin account required");
        }
        return new com.anvesh.dto.schoolaccountstatusresponse(admin.getSchool());
    }

}
