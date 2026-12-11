package com.hmagro.plough;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="material_issue_lines")
public class MaterialIssueLine {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long issueId; private Long partId; private String partNo; private String partName; private String unit;
 @Column(nullable=false,precision=14,scale=3) private BigDecimal issuedQty;
 public Long getId(){return id;} public Long getIssueId(){return issueId;} public void setIssueId(Long v){issueId=v;} public Long getPartId(){return partId;} public void setPartId(Long v){partId=v;}
 public String getPartNo(){return partNo;} public void setPartNo(String v){partNo=v;} public String getPartName(){return partName;} public void setPartName(String v){partName=v;}
 public String getUnit(){return unit;} public void setUnit(String v){unit=v;} public BigDecimal getIssuedQty(){return issuedQty;} public void setIssuedQty(BigDecimal v){issuedQty=v;}
}
