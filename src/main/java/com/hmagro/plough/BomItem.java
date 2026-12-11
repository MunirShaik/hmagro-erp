package com.hmagro.plough;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="bom_items")
public class BomItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long bomId;
 private Long partId;
 @Column(nullable=false) private String partNo;
 @Column(nullable=false) private String partName;
 @Column(nullable=false,precision=12,scale=3) private BigDecimal quantityPerUnit=BigDecimal.ONE;
 private String unit="Nos";
 private String notes;
 public Long getId(){return id;} public Long getBomId(){return bomId;} public void setBomId(Long v){bomId=v;}
 public Long getPartId(){return partId;} public void setPartId(Long v){partId=v;}
 public String getPartNo(){return partNo;} public void setPartNo(String v){partNo=v;}
 public String getPartName(){return partName;} public void setPartName(String v){partName=v;}
 public BigDecimal getQuantityPerUnit(){return quantityPerUnit;} public void setQuantityPerUnit(BigDecimal v){quantityPerUnit=v;}
 public String getUnit(){return unit;} public void setUnit(String v){unit=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
