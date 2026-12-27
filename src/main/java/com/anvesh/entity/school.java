package com.anvesh.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name="schools")

public class school {



    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long schoolId;

    @Column(nullable = false)
  private String schoolName;
  private String address;
  private String email;
  private String phone;
  @Column(unique = true, length = 32)
  private String schoolCode;
  private String board;
  private String status;

  private LocalDateTime createdAt=LocalDateTime.now();



  public Long getSchoolId(){
      return schoolId;
  }

  public void setSchoolId(Long schoolId){
      this.schoolId=schoolId;
  }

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

  public String getEmail(){
      return email;
  }
  public void setEmail(String email){
      this.email=email;
  }

  public String getphone(){
      return phone;
  }

  public String getPhone(){
      return phone;
  }
  public void setPhone(String phone){
      this.phone=phone;
  }

  public LocalDateTime getCreatedAt(){
      return createdAt;
  }

  public String getSchollcode(){
      return schoolCode;
  }

  public String getSchoolCode(){
      return schoolCode;
  }
  public void setSchoolCode(String schoolCode){
      this.schoolCode=schoolCode;
  }

  public String getBoard(){
      return board;
  }
  public void setBoard(String board){
      this.board=board;
  }

  public String getStatus(){
      return status;
  }
  public void setStatus(String status){
      this.status=status;
  }



}
