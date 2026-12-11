package com.hmagro.plough;
public class MaterialPlanningRow {
 private final WorkOrder workOrder; private final int componentLines,shortageLines; private final boolean bomLinked,reserved,issued;
 public MaterialPlanningRow(WorkOrder workOrder,int componentLines,int shortageLines,boolean bomLinked,boolean reserved,boolean issued){this.workOrder=workOrder;this.componentLines=componentLines;this.shortageLines=shortageLines;this.bomLinked=bomLinked;this.reserved=reserved;this.issued=issued;}
 public WorkOrder getWorkOrder(){return workOrder;} public int getComponentLines(){return componentLines;} public int getShortageLines(){return shortageLines;} public boolean isBomLinked(){return bomLinked;} public boolean isReserved(){return reserved;} public boolean isIssued(){return issued;}
}
