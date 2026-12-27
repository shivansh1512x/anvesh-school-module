package com.anvesh.dto;

import com.anvesh.entity.school;

public class schooldirectoryresponse {
    private final Long schoolId;
    private final String schoolName;
    private final String address;
    private final String board;

    public schooldirectoryresponse(school value) {
        this.schoolId = value.getSchoolId();
        this.schoolName = value.getSchoolName();
        this.address = value.getAddress();
        this.board = value.getBoard();
    }
    public Long getSchoolId() { return schoolId; }
    public String getSchoolName() { return schoolName; }
    public String getAddress() { return address; }
    public String getBoard() { return board; }
}
