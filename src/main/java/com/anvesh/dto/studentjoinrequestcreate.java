package com.anvesh.dto;

import jakarta.validation.constraints.NotBlank;

public class studentjoinrequestcreate {
    @NotBlank(message = "School code is required")
    private String schoolCode;
    public String getSchoolCode() { return schoolCode; }
    public void setSchoolCode(String schoolCode) { this.schoolCode = schoolCode; }
}
