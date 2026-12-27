
package com.anvesh.dto;

public class teacherresponse {

    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private boolean emailVerified;
    private boolean enabled;
    private Long schoolId;

    public teacherresponse(Long userId, String fullName,
                           String email, String role,
                           boolean emailVerified,
                           boolean enabled, Long schoolId) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.emailVerified = emailVerified;
        this.enabled = enabled;
        this.schoolId = schoolId;
    }

    public Long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isEnabled() { return enabled; }
    public Long getSchoolId() { return schoolId; }
}
