package com.hiretrack.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
@Entity @Table(name="interviews")
public class Interview {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Candidate candidate;
 @ManyToOne(optional=false) private Interviewer interviewer;
 @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm") private LocalDateTime startTime;
 @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm") private LocalDateTime endTime;
 private String roundName="Technical"; private String mode="Online"; private String meetingLink; private String status="Scheduled";
 public Interview(){} public Long getId(){return id;} public void setId(Long v){id=v;}
 public Candidate getCandidate(){return candidate;} public void setCandidate(Candidate v){candidate=v;}
 public Interviewer getInterviewer(){return interviewer;} public void setInterviewer(Interviewer v){interviewer=v;}
 public LocalDateTime getStartTime(){return startTime;} public void setStartTime(LocalDateTime v){startTime=v;}
 public LocalDateTime getEndTime(){return endTime;} public void setEndTime(LocalDateTime v){endTime=v;}
 public String getRoundName(){return roundName;} public void setRoundName(String v){roundName=v;}
 public String getMode(){return mode;} public void setMode(String v){mode=v;}
 public String getMeetingLink(){return meetingLink;} public void setMeetingLink(String v){meetingLink=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}