package com.hmagro.plough;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="manufacturing_orders")
public class ManufacturingOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String orderNo;
 @Column(nullable=false) private Long partId;
 @Column(nullable=false) private Integer plannedQty;
 private Integer completedQty=0;
 @Column(nullable=false) private String buildMode="STOCK_BUILD";
 private Long linkedWorkOrderId;
 @Column(nullable=false) private String status="PLANNED";
 private LocalDateTime createdAt=LocalDateTime.now();
 @Column(length=1000) private String notes;
 public Long getId(){return id;} public String getOrderNo(){return orderNo;} public void setOrderNo(String v){orderNo=v;} public Long getPartId(){return partId;} public void setPartId(Long v){partId=v;} public Integer getPlannedQty(){return plannedQty;} public void setPlannedQty(Integer v){plannedQty=v;} public Integer getCompletedQty(){return completedQty;} public void setCompletedQty(Integer v){completedQty=v;} public String getBuildMode(){return buildMode;} public void setBuildMode(String v){buildMode=v;} public Long getLinkedWorkOrderId(){return linkedWorkOrderId;} public void setLinkedWorkOrderId(Long v){linkedWorkOrderId=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public LocalDateTime getCreatedAt(){return createdAt;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
