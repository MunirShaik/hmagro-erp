package com.hmagro.plough;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="material_reservations")
public class MaterialReservation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long workOrderId; @Column(nullable=false) private Long partId;
 private String partNo; private String partName; private String unit;
 @Column(nullable=false,precision=14,scale=3) private BigDecimal requiredQty;
 @Column(nullable=false,precision=14,scale=3) private BigDecimal reservedQty;
 private String status="RESERVED"; private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Long getWorkOrderId(){return workOrderId;} public void setWorkOrderId(Long v){workOrderId=v;}
 public Long getPartId(){return partId;} public void setPartId(Long v){partId=v;} public String getPartNo(){return partNo;} public void setPartNo(String v){partNo=v;}
 public String getPartName(){return partName;} public void setPartName(String v){partName=v;} public String getUnit(){return unit;} public void setUnit(String v){unit=v;}
 public BigDecimal getRequiredQty(){return requiredQty;} public void setRequiredQty(BigDecimal v){requiredQty=v;} public BigDecimal getReservedQty(){return reservedQty;} public void setReservedQty(BigDecimal v){reservedQty=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}
