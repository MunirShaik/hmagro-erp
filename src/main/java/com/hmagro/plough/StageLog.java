package com.hmagro.plough;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="production_stage_logs")
public class StageLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long workOrderId; private String stage; private String status; private Integer quantity;
 private String assignedTo; private String remarks; private LocalDateTime updatedAt=LocalDateTime.now();
 public Long getId(){return id;} public Long getWorkOrderId(){return workOrderId;} public void setWorkOrderId(Long v){workOrderId=v;}
 public String getStage(){return stage;} public void setStage(String v){stage=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
 public String getAssignedTo(){return assignedTo;} public void setAssignedTo(String v){assignedTo=v;}
 public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;}
 public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
}
