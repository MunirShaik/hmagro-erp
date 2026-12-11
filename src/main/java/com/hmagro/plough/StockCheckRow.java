package com.hmagro.plough;
import java.math.BigDecimal;
public class StockCheckRow {
 private final BomItem bomItem; private final BigDecimal required,onHand,reserved,available,ownReserved,issuedQty,shortage; private final String unit,stockUnit; private final boolean unitMismatch;
 public StockCheckRow(BomItem b,BigDecimal r,BigDecimal h,BigDecimal v,BigDecimal a,BigDecimal own,BigDecimal issued,String u,String su){bomItem=b;required=r;onHand=h;reserved=v;available=a;ownReserved=own;issuedQty=issued;unit=u;stockUnit=su;unitMismatch=su!=null&&u!=null&&!su.equalsIgnoreCase(u);shortage=r.subtract(a.add(own).add(issued)).max(BigDecimal.ZERO);}
 public BomItem getBomItem(){return bomItem;} public BigDecimal getRequired(){return required;} public BigDecimal getOnHand(){return onHand;} public BigDecimal getReserved(){return reserved;} public BigDecimal getAvailable(){return available;} public BigDecimal getOwnReserved(){return ownReserved;} public BigDecimal getIssuedQty(){return issuedQty;} public BigDecimal getShortage(){return shortage;} public String getUnit(){return unit;} public String getStockUnit(){return stockUnit;} public boolean isUnitMismatch(){return unitMismatch;} public boolean isShort(){return unitMismatch||shortage.compareTo(BigDecimal.ZERO)>0;}
}
