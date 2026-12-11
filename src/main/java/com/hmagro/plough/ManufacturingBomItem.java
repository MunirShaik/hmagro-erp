package com.hmagro.plough;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="manufacturing_bom_items")
public class ManufacturingBomItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="manufacturing_bom_id",nullable=false) private Long manufacturingBomId;
 @Column(name="material_id") private Long materialId;
 @Column(name="component_part_id") private Long componentPartId;
 @Column(name="line_type",nullable=false) private String lineType="RAW_MATERIAL";
 @Column(nullable=false,precision=14,scale=3) private BigDecimal quantityPerComponent;
 private String unit; private String notes;
 public Long getId(){return id;} public Long getManufacturingBomId(){return manufacturingBomId;} public void setManufacturingBomId(Long v){manufacturingBomId=v;}
 public Long getMaterialId(){return materialId;} public void setMaterialId(Long v){materialId=v;} public Long getComponentPartId(){return componentPartId;} public void setComponentPartId(Long v){componentPartId=v;}
 public String getLineType(){return lineType;} public void setLineType(String v){lineType=v;}
 public BigDecimal getQuantityPerComponent(){return quantityPerComponent;} public void setQuantityPerComponent(BigDecimal v){quantityPerComponent=v;} public String getUnit(){return unit;} public void setUnit(String v){unit=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
