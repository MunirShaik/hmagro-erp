package com.hmagro.plough;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="manufacturing_job_steps")
public class ManufacturingJobStep {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long manufacturingOrderId;
 private Integer sequenceNo;
 @Column(nullable=false) private String operationName;
 private String workCenter; private String instructions;
 @Column(nullable=false) private String status="PENDING";
 private String assignedTo; @Column(length=1000) private String remarks; private LocalDateTime completedAt;
 public Long getId(){return id;} public Long getManufacturingOrderId(){return manufacturingOrderId;} public void setManufacturingOrderId(Long v){manufacturingOrderId=v;} public Integer getSequenceNo(){return sequenceNo;} public void setSequenceNo(Integer v){sequenceNo=v;} public String getOperationName(){return operationName;} public void setOperationName(String v){operationName=v;} public String getWorkCenter(){return workCenter;} public void setWorkCenter(String v){workCenter=v;} public String getInstructions(){return instructions;} public void setInstructions(String v){instructions=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getAssignedTo(){return assignedTo;} public void setAssignedTo(String v){assignedTo=v;} public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;} public LocalDateTime getCompletedAt(){return completedAt;} public void setCompletedAt(LocalDateTime v){completedAt=v;}
}
