package com.hiretrack.model;
import jakarta.persistence.*;
@Entity @Table(name="candidates")
public class Candidate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String fullName; @Column(unique=true) private String email; private String phone; private String jobRole; private String status="Pending";
 public Candidate(){} public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getJobRole(){return jobRole;} public void setJobRole(String v){jobRole=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}