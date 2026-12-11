package com.hmagro.plough;
import jakarta.persistence.*;
@Entity @Table(name="manufacturing_boms", uniqueConstraints=@UniqueConstraint(columnNames="part_id"))
public class ManufacturingBom {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="part_id",nullable=false) private Long partId;
 private String version="1.0"; @Column(length=1000) private String notes;
 public Long getId(){return id;} public Long getPartId(){return partId;} public void setPartId(Long v){partId=v;}
 public String getVersion(){return version;} public void setVersion(String v){version=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
