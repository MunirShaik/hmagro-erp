package com.hmagro.plough;
import jakarta.persistence.*;
@Entity @Table(name="manufacturing_operations")
public class ManufacturingOperation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="manufacturing_bom_id",nullable=false) private Long manufacturingBomId;
 @Column(nullable=false) private Integer sequenceNo;
 @Column(nullable=false) private String operationName;
 private String workCenter; private String instructions;
 public Long getId(){return id;} public Long getManufacturingBomId(){return manufacturingBomId;} public void setManufacturingBomId(Long v){manufacturingBomId=v;} public Integer getSequenceNo(){return sequenceNo;} public void setSequenceNo(Integer v){sequenceNo=v;} public String getOperationName(){return operationName;} public void setOperationName(String v){operationName=v;} public String getWorkCenter(){return workCenter;} public void setWorkCenter(String v){workCenter=v;} public String getInstructions(){return instructions;} public void setInstructions(String v){instructions=v;}
}
