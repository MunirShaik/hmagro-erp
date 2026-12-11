package com.hmagro.plough;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="part_stock", uniqueConstraints=@UniqueConstraint(columnNames="part_id"))
public class PartStock {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="part_id",nullable=false) private Long partId;
 @Column(nullable=false,precision=14,scale=3) private BigDecimal onHandQty=BigDecimal.ZERO;
 @Column(nullable=false,precision=14,scale=3) private BigDecimal reservedQty=BigDecimal.ZERO;
 private String unit="Nos"; private String location;
 public Long getId(){return id;} public Long getPartId(){return partId;} public void setPartId(Long v){partId=v;}
 public BigDecimal getOnHandQty(){return onHandQty;} public void setOnHandQty(BigDecimal v){onHandQty=v;}
 public BigDecimal getReservedQty(){return reservedQty;} public void setReservedQty(BigDecimal v){reservedQty=v;}
 public BigDecimal getAvailableQty(){return (onHandQty==null?BigDecimal.ZERO:onHandQty).subtract(reservedQty==null?BigDecimal.ZERO:reservedQty);}
 public String getUnit(){return unit;} public void setUnit(String v){unit=v;} public String getLocation(){return location;} public void setLocation(String v){location=v;}
}
