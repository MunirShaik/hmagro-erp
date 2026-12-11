package com.hmagro.plough;
import jakarta.persistence.*;
@Entity @Table(name="parts")
public class Part {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="part_name",nullable=false) private String name;
 @Column(unique=true) private String partNo;
 private String partCode;
 private String subCategory;
 private String category;
 private String categoryCode;
 @Column(name="component_type",nullable=false) private String componentType="UNCLASSIFIED";
 private String preferredSupplyMode="SUPPLIER";
 @Column(name="internal_code",unique=true) private String internalCode;
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getPartNo(){return partNo;} public void setPartNo(String v){partNo=v;}
 public String getPartCode(){return partCode;} public void setPartCode(String v){partCode=v;}
 public String getSubCategory(){return subCategory;} public void setSubCategory(String v){subCategory=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getCategoryCode(){return categoryCode;} public void setCategoryCode(String v){categoryCode=v;}
 public String getComponentType(){return componentType;} public void setComponentType(String v){componentType=(v==null||v.isBlank()?"UNCLASSIFIED":v);}
 public String getPreferredSupplyMode(){return preferredSupplyMode;} public void setPreferredSupplyMode(String v){preferredSupplyMode=v;}
 public String getInternalCode(){return internalCode;} public void setInternalCode(String v){internalCode=v;}
}
