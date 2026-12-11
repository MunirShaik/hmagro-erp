package com.hmagro.plough;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="raw_materials")
public class Material {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 private String grade;
 private String specification;
 private String unit="Kg";
 private BigDecimal stockQty=BigDecimal.ZERO;
 private BigDecimal reorderLevel=BigDecimal.ZERO;
 private BigDecimal averageRate=BigDecimal.ZERO;
 private String storageLocation;
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getGrade(){return grade;} public void setGrade(String v){grade=v;}
 public String getSpecification(){return specification;} public void setSpecification(String v){specification=v;}
 public String getUnit(){return unit;} public void setUnit(String v){unit=v;}
 public BigDecimal getStockQty(){return stockQty;} public void setStockQty(BigDecimal v){stockQty=v;}
 public BigDecimal getReorderLevel(){return reorderLevel;} public void setReorderLevel(BigDecimal v){reorderLevel=v;}
 public BigDecimal getAverageRate(){return averageRate;} public void setAverageRate(BigDecimal v){averageRate=v;}
 public String getStorageLocation(){return storageLocation;} public void setStorageLocation(String v){storageLocation=v;}
}
