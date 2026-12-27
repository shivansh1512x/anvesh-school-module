package com.anvesh.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class schoolregistrationrequest {

    @NotBlank
    private String schoolName;

    @NotBlank
    private String address;

    @Email
    private String schoolEmail;

    @NotBlank
    private String phone;

    @NotBlank
    private String adminFullName;

    @NotBlank
    @Email
    private String adminEmail;

    @NotBlank
    @Size(min = 12, max = 72)
    private String adminPassword;

    public String getSchoolName(){
        return schoolName;
    }
    public void setSchoolName(String schoolName){
        this.schoolName=schoolName;
    }

    public String getAddress(){
        return address;
    }
    public void setAddress(String address){
        this.address=address;
    }

    public String getSchoolEmail(){
        return schoolEmail;
    }
    public void setSchoolEmail(String email){
        this.schoolEmail=schoolEmail;
    }

    public String getPhone(){
        return phone;
    }
    public void setPhone(String phone){
        this.phone=phone;
    }

    public String getAdminFullName(){
        return adminFullName;
    }
    public void setAdminFullName(String adminFullName){
        this.adminFullName=adminFullName;
    }

    public String getAdminEmail(){
        return adminEmail;
    }
    public void setAdminEmail(String adminEmail){
        this.adminEmail=adminEmail;
    }

    public String getAdminPassword(){
        return adminPassword;
    }
    public void setAdminPassword(String adminPassword){
        this.adminPassword=adminPassword;
    }


}
