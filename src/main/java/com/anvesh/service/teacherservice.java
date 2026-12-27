package com.anvesh.service;

import com.anvesh.dto.teacherpasswordchangeRequest;
import com.anvesh.dto.teacherrequest;
import com.anvesh.dto.teacherresponse;
import com.anvesh.dto.teacherpasswordrequest;
import com.anvesh.entity.user;
import com.anvesh.entity.teacherinvitationtoken;
import com.anvesh.repository.userrpo;
import com.anvesh.repository.teacherinvitationtokenrepo;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class teacherservice {

    private final userrpo userrpo;
    private final teacherinvitationtokenrepo tokenrepo;
    private final PasswordEncoder passwordEncoder;
    private final emailverificationservice emailverificationservice;
    private final emailoutboxservice emailoutboxservice;

    private final SecureRandom secureRandom = new SecureRandom();

    public teacherservice(
            userrpo userrpo,
            teacherinvitationtokenrepo tokenrepo,
            PasswordEncoder passwordEncoder,
            emailverificationservice emailverificationservice,
            emailoutboxservice emailoutboxservice
            )
    {
        this.userrpo = userrpo;
        this.tokenrepo = tokenrepo;
        this.passwordEncoder = passwordEncoder;
        this.emailverificationservice = emailverificationservice;
        this.emailoutboxservice=emailoutboxservice;
    }

    private user getSchoolAdmin(String email) {
        user admin = userrpo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Admin account not found"));

        if (!"SCHOOL_ADMIN".equals(admin.getRole())
                || admin.getSchool() == null
                || !admin.isEnabled()
                || !admin.isEmailVerified()) {
            throw new IllegalArgumentException("School Admin access required");
        }
        if (admin.getSchool().getStatus() != null
                && !"APPROVED".equalsIgnoreCase(admin.getSchool().getStatus())) {
            throw new IllegalArgumentException("Your school registration is not approved yet");
        }
        return admin;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Token hashing unavailable", e);
        }
    }

    private String createToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }



    private teacherresponse toResponse(user teacher) {
        return new teacherresponse(
                teacher.getUserId(),
                teacher.getFullName(),
                teacher.getEmail(),
                teacher.getRole(),
                teacher.isEmailVerified(),
                teacher.isEnabled(),
                teacher.getSchool().getSchoolId()
        );
    }

    @Transactional
    public teacherresponse inviteTeacher(String adminEmail, teacherrequest request) {

        user admin = getSchoolAdmin(adminEmail);
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userrpo.existsByEmail(email)) {
            throw new IllegalArgumentException("This email is already registered");
        }

        user teacher = new user();
        teacher.setFullName(request.getFullName().trim());
        teacher.setEmail(email);
        teacher.setRole("TEACHER");
        teacher.setSchool(admin.getSchool());
        teacher.setEmailVerified(false);
        teacher.setEnabled(false);

        // Random, undisclosed password: teacher must set their own password.
        byte[] randomPassword = new byte[48];
        secureRandom.nextBytes(randomPassword);
        teacher.setPasswordHash(passwordEncoder.encode(
                Base64.getEncoder().encodeToString(randomPassword)));

        user savedTeacher = userrpo.save(teacher);

        String rawToken = createToken();

        teacherinvitationtoken invitation = new teacherinvitationtoken();
        invitation.setUser(savedTeacher);
        invitation.setTokenHash(hashToken(rawToken));
        invitation.setExpiresAt(LocalDateTime.now().plusHours(48));

        tokenrepo.save(invitation);

        this.emailoutboxservice.queueTeacherInvitationEmail(email, rawToken);

        return toResponse(savedTeacher);

        // Invitation email delivery is connected in the email-outbox batch.
        // Do not return or log rawToken.


    }

    @Transactional(readOnly = true)
    public List<teacherresponse> getTeachers(String adminEmail) {
        user admin = getSchoolAdmin(adminEmail);

        return userrpo.findAllBySchool_SchoolIdAndRole(
                        admin.getSchool().getSchoolId(), "TEACHER")
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public teacherresponse getTeacher(String adminEmail, Long teacherId) {
        user admin = getSchoolAdmin(adminEmail);

        user teacher = userrpo
                .findByUserIdAndSchool_SchoolIdAndRole(
                        teacherId, admin.getSchool().getSchoolId(), "TEACHER")
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));

        return toResponse(teacher);
    }

    @Transactional
    public teacherresponse updateTeacher(
            String adminEmail, Long teacherId, teacherrequest request) {

        user admin = getSchoolAdmin(adminEmail);

        user teacher = userrpo
                .findByUserIdAndSchool_SchoolIdAndRole(
                        teacherId, admin.getSchool().getSchoolId(), "TEACHER")
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));

        teacher.setFullName(request.getFullName().trim());
        return toResponse(userrpo.save(teacher));
    }

    @Transactional
    public teacherresponse setTeacherEnabled(
            String adminEmail, Long teacherId, boolean enabled) {

        user admin = getSchoolAdmin(adminEmail);

        user teacher = userrpo
                .findByUserIdAndSchool_SchoolIdAndRole(
                        teacherId, admin.getSchool().getSchoolId(), "TEACHER")
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));

        teacher.setEnabled(enabled);
        return toResponse(userrpo.save(teacher));
    }

    @Transactional
    public void setupTeacherPassword(teacherpasswordrequest request) {

        String tokenHash = hashToken(request.getToken());

        teacherinvitationtoken invitation = tokenrepo.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid invitation"));

        if (!invitation.getExpiresAt().isAfter(LocalDateTime.now())) {
            tokenrepo.delete(invitation);
            throw new IllegalArgumentException("Invitation has expired");
        }

        user teacher = invitation.getUser();

        if (!"TEACHER".equals(teacher.getRole())
                || teacher.isEnabled()
                || teacher.isEmailVerified()) {
            throw new IllegalArgumentException("Invalid or already used invitation");
        }
        teacher.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        teacher.setEnabled(true);
        teacher.setEmailVerified(false);

        userrpo.save(teacher);
        tokenrepo.delete(invitation);

        // Sends a separate email-verification token through the existing service.
        String verificationToken =
                emailverificationservice.generateToken(teacher);

        emailoutboxservice.queueVerificationEmail(
                teacher.getEmail(),
                verificationToken
        );

    }


    @Transactional
    public teacherresponse resendTeacherInvitation(
            String adminEmail, Long teacherId) {

        user admin = getSchoolAdmin(adminEmail);

        user teacher = userrpo
                .findByUserIdAndSchool_SchoolIdAndRole(
                        teacherId,
                        admin.getSchool().getSchoolId(),
                        "TEACHER")
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found"));

        if (teacher.isEnabled() || teacher.isEmailVerified()) {
            throw new IllegalArgumentException(
                    "Invitation cannot be resent for this account");
        }

        // Invalidate the previous invitation token.
        tokenrepo.deleteByUser_UserId(teacher.getUserId());
        tokenrepo.flush();

        String rawToken = createToken();

        teacherinvitationtoken invitation = new teacherinvitationtoken();
        invitation.setUser(teacher);
        invitation.setTokenHash(hashToken(rawToken));
        invitation.setExpiresAt(LocalDateTime.now().plusHours(48));

        tokenrepo.save(invitation);

        emailoutboxservice.queueTeacherInvitationEmail(
                teacher.getEmail(), rawToken);

        return toResponse(teacher);
    }


    @Transactional
    public void cancelTeacherInvitation(String adminEmail, Long teacherId) {

        user admin = getSchoolAdmin(adminEmail);

        user teacher = userrpo
                .findByUserIdAndSchool_SchoolIdAndRole(
                        teacherId,
                        admin.getSchool().getSchoolId(),
                        "TEACHER")
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found"));

        if (teacher.isEnabled() || teacher.isEmailVerified()) {
            throw new IllegalArgumentException(
                    "Only pending teacher invitations can be cancelled");
        }

        tokenrepo.deleteByUser_UserId(teacher.getUserId());

        teacher.setEnabled(false);
        userrpo.save(teacher);
    }


    @Transactional(readOnly = true)
    public teacherresponse getMyTeacherProfile(String email) {

        user teacher = userrpo.findByEmail(
                        email.toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher account not found"));

        if (!"TEACHER".equals(teacher.getRole())) {
            throw new IllegalArgumentException("Teacher access required");
        }

        return toResponse(teacher);
    }


    @Transactional
    public void changeTeacherPassword(
            String email, teacherpasswordchangeRequest request) {

        user teacher = userrpo.findByEmail(
                        email.toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found"));

        if (!"TEACHER".equals(teacher.getRole())
                || !teacher.isEnabled()
                || !teacher.isEmailVerified()) {
            throw new IllegalArgumentException("Teacher access required");
        }

        if (!passwordEncoder.matches(
                request.getCurrentPassword(), teacher.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (passwordEncoder.matches(
                request.getNewPassword(), teacher.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "New password must be different");
        }

        teacher.setPasswordHash(
                passwordEncoder.encode(request.getNewPassword()));

        userrpo.save(teacher);
    }


}