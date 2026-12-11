package com.hmagro.plough;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity @Table(name="work_orders")
public class WorkOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true) private String orderNo;
 private String productName="Hydraulic Reversible MB Plough";
 private String productModel;
 private Integer plannedQty=1;
 private Integer completedQty=0;
 private String priority="Normal";
 private String status="Planning";
 private String currentStage="Material Planning";
 private LocalDate targetDate;
 private String notes;
 public Long getId(){return id;} public String getOrderNo(){return orderNo;} public void setOrderNo(String v){orderNo=v;}
 public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
 public String getProductModel(){return productModel;} public void setProductModel(String v){productModel=v;}
 public Integer getPlannedQty(){return plannedQty;} public void setPlannedQty(Integer v){plannedQty=v;}
 public Integer getCompletedQty(){return completedQty;} public void setCompletedQty(Integer v){completedQty=v;}
 public String getPriority(){return priority;} public void setPriority(String v){priority=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getCurrentStage(){return currentStage;} public void setCurrentStage(String v){currentStage=v;}
 public LocalDate getTargetDate(){return targetDate;} public void setTargetDate(LocalDate v){targetDate=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
