package com.hmagro.plough;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="material_issues")
public class MaterialIssue {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long workOrderId; @Column(nullable=false,unique=true) private String issueNo;
 private String issuedBy; private String notes; private LocalDateTime issuedAt=LocalDateTime.now();
 public Long getId(){return id;} public Long getWorkOrderId(){return workOrderId;} public void setWorkOrderId(Long v){workOrderId=v;}
 public String getIssueNo(){return issueNo;} public void setIssueNo(String v){issueNo=v;} public String getIssuedBy(){return issuedBy;} public void setIssuedBy(String v){issuedBy=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public LocalDateTime getIssuedAt(){return issuedAt;}
}
