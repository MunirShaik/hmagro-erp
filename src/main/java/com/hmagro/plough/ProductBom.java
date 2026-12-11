package com.hmagro.plough;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="product_boms")
public class ProductBom {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String productModel;
 @Column(nullable=false) private String productName;
 private String version="1.0";
 private String notes;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public String getProductModel(){return productModel;} public void setProductModel(String v){productModel=v;}
 public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
 public String getVersion(){return version;} public void setVersion(String v){version=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
