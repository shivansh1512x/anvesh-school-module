package com.anvesh.dto;

public class schoolregistrationresponse {

    private Long schoolId;
    private String schoolName;
    private String message;

    public schoolregistrationresponse(Long schoolId, String schoolName, String message){
        this.schoolId=schoolId;
        this.schoolName=schoolName;
        this.message=message;
    }

    public Long getSchoolId(){
        return schoolId;
    }
    public String getSchoolName(){
        return schoolName;
    }
    public String getMessage(){
        return message;
    }
}
