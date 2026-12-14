package com.hmagro.plough;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate; import java.time.LocalDateTime; import java.math.BigDecimal; import java.util.*; import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import java.io.InputStream;
import java.io.IOException;
@Controller
public class WebController {
 private final PartRepository parts; private final MaterialRepository materials; private final WorkOrderRepository orders; private final StageLogRepository logs; private final ProductBomRepository boms; private final BomItemRepository bomItems; private final PartStockRepository partStocks; private final MaterialReservationRepository reservations; private final MaterialIssueRepository issues; private final MaterialIssueLineRepository issueLines; private final ManufacturingBomRepository manufacturingBoms; private final ManufacturingBomItemRepository manufacturingBomItems; private final ManufacturingOperationRepository manufacturingOperations;
 private static final List<String> STAGES=List.of("Material Planning","Cutting","Drilling","Bending / Forming","Machining","Fabrication","Welding","Sub-Assembly","Final Assembly","Quality Inspection","Painting","Tagging","Finished Goods");
 public WebController(PartRepository p,MaterialRepository m,WorkOrderRepository o,StageLogRepository l,ProductBomRepository b, BomItemRepository bi, PartStockRepository ps, MaterialReservationRepository mr, MaterialIssueRepository ir, MaterialIssueLineRepository il, ManufacturingBomRepository mb, ManufacturingBomItemRepository mbi, ManufacturingOperationRepository mo){parts=p;materials=m;orders=o;logs=l;boms=b;bomItems=bi;partStocks=ps;reservations=mr;issues=ir;issueLines=il;manufacturingBoms=mb;manufacturingBomItems=mbi;manufacturingOperations=mo;}
 @GetMapping("/") public String dashboard(Model model){
  model.addAttribute("partCount",parts.count()); model.addAttribute("materialCount",materials.count());
  model.addAttribute("orderCount",orders.count()); model.addAttribute("activeOrders",orders.findAll().stream().filter(o->!"Completed".equals(o.getStatus())).count());
  model.addAttribute("lowStock",materials.findAll().stream().filter(m->m.getStockQty()!=null && m.getReorderLevel()!=null && m.getStockQty().compareTo(m.getReorderLevel())<=0).toList());
  model.addAttribute("orders",orders.findAll()); model.addAttribute("stages",STAGES); return "dashboard";
 }
 @GetMapping("/parts") public String parts(@RequestParam(required=false) String q,@RequestParam(required=false) String type,Model model){
  List<Part> all=q==null||q.isBlank()?parts.findAll():parts.findByNameContainingIgnoreCaseOrPartNoContainingIgnoreCase(q,q);
  if(type!=null&&!type.isBlank()) all=all.stream().filter(p->type.equalsIgnoreCase(p.getComponentType())).toList();
  model.addAttribute("parts",all); model.addAttribute("q",q); model.addAttribute("type",type);
  model.addAttribute("allPartCount",parts.count());
  model.addAttribute("unclassifiedCount",parts.findAll().stream().filter(p->"UNCLASSIFIED".equals(p.getComponentType())).count());
  model.addAttribute("componentTypes",List.of("UNCLASSIFIED","PURCHASED","MANUFACTURED","SUB_ASSEMBLY"));
  return "parts";
 }
 @GetMapping("/parts/classification-template") public void classificationTemplate(jakarta.servlet.http.HttpServletResponse response) throws IOException {
  writePartClassificationWorkbook(response,"HM_Agro_Part_Classification_Template.xlsx",true);
 }
 @GetMapping("/parts/export-classification") public void exportPartClassification(jakarta.servlet.http.HttpServletResponse response) throws IOException {
  writePartClassificationWorkbook(response,"HM_Agro_Parts_Classification_Export.xlsx",false);
 }
 private void writePartClassificationWorkbook(jakarta.servlet.http.HttpServletResponse response,String filename,boolean template) throws IOException {
  response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
  response.setHeader("Content-Disposition","attachment; filename=\""+filename+"\"");
  try(Workbook wb=new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
   Sheet sh=wb.createSheet("Part Classification"); Row h=sh.createRow(0);
   String[] headers={"Part No","Part Name","Category","Subcategory","Component Type","Preferred Supply Mode","Notes"};
   CellStyle hs=wb.createCellStyle(); Font f=wb.createFont(); f.setBold(true); hs.setFont(f); hs.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex()); hs.setFillPattern(FillPatternType.SOLID_FOREGROUND);
   for(int c=0;c<headers.length;c++){Cell cell=h.createCell(c);cell.setCellValue(headers[c]);cell.setCellStyle(hs);}
   int r=1; for(Part part:parts.findAll()) {Row row=sh.createRow(r++); row.createCell(0).setCellValue(nvl(part.getPartNo()));row.createCell(1).setCellValue(nvl(part.getName()));row.createCell(2).setCellValue(nvl(part.getCategory()));row.createCell(3).setCellValue(nvl(part.getSubCategory()));row.createCell(4).setCellValue(template?"":nvl(part.getComponentType()));row.createCell(5).setCellValue(template?"":nvl(part.getPreferredSupplyMode()));row.createCell(6).setCellValue("");}
   if(template){DataValidationHelper helper=sh.getDataValidationHelper();DataValidationConstraint types=helper.createExplicitListConstraint(new String[]{"UNCLASSIFIED","PURCHASED","MANUFACTURED","SUB_ASSEMBLY"});DataValidation typeValidation=helper.createValidation(types,new CellRangeAddressList(1,Math.max(200,parts.findAll().size()+50),4,4));typeValidation.setShowErrorBox(true);sh.addValidationData(typeValidation);DataValidationConstraint modes=helper.createExplicitListConstraint(new String[]{"SUPPLIER","IN_HOUSE"});DataValidation modeValidation=helper.createValidation(modes,new CellRangeAddressList(1,Math.max(200,parts.findAll().size()+50),5,5));modeValidation.setShowErrorBox(true);sh.addValidationData(modeValidation);}
   for(int c=0;c<headers.length;c++)sh.autoSizeColumn(c);
   sh.setColumnWidth(1,Math.max(sh.getColumnWidth(1),8500));sh.setColumnWidth(6,5000);sh.createFreezePane(0,1); wb.write(response.getOutputStream());
  }
 }
 private String nvl(String value){return value==null?"":value;}
 @PostMapping("/parts/import-classification") @Transactional public String importPartClassification(@RequestParam("file") MultipartFile file,RedirectAttributes ra){
  if(file==null||file.isEmpty()){ra.addFlashAttribute("error","Choose a completed classification Excel file first.");return "redirect:/parts";}
  Set<String> allowedTypes=Set.of("UNCLASSIFIED","PURCHASED","MANUFACTURED","SUB_ASSEMBLY"); Set<String> allowedModes=Set.of("SUPPLIER","IN_HOUSE");
  Map<String,Part> byNo=new HashMap<>();for(Part p:parts.findAll())if(p.getPartNo()!=null)byNo.put(p.getPartNo().trim().toUpperCase(Locale.ROOT),p);
  List<String> errors=new ArrayList<>();int updated=0;
  try(InputStream in=file.getInputStream();Workbook wb=WorkbookFactory.create(in)){
   Sheet sh=wb.getSheet("Part Classification");if(sh==null)sh=wb.getSheetAt(0);if(sh==null||sh.getLastRowNum()<1){ra.addFlashAttribute("error","The workbook has no classification rows.");return "redirect:/parts";}
   DataFormatter fmt=new DataFormatter();Row header=sh.getRow(0);Map<String,Integer> cols=new HashMap<>();if(header!=null)for(Cell c:header){String key=fmt.formatCellValue(c).trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z]","");cols.put(key,c.getColumnIndex());}
   Integer noCol=cols.get("partno"),typeCol=cols.get("componenttype"),modeCol=cols.get("preferredsupplymode");
   if(noCol==null||typeCol==null){ra.addFlashAttribute("error","Required headers: Part No and Component Type. Download the template and keep its headers unchanged.");return "redirect:/parts";}
   Set<String> seen=new HashSet<>();
   for(int ri=1;ri<=sh.getLastRowNum();ri++){Row row=sh.getRow(ri);if(row==null)continue;String no=fmt.formatCellValue(row.getCell(noCol)).trim();String type=fmt.formatCellValue(row.getCell(typeCol)).trim().toUpperCase(Locale.ROOT);String mode=modeCol==null?"":fmt.formatCellValue(row.getCell(modeCol)).trim().toUpperCase(Locale.ROOT);
    if(no.isBlank()&&type.isBlank()&&mode.isBlank())continue;int excelRow=ri+1;String key=no.toUpperCase(Locale.ROOT);
    if(no.isBlank()){errors.add("Row "+excelRow+": Part No is required.");continue;}if(!seen.add(key)){errors.add("Row "+excelRow+": duplicate Part No "+no+".");continue;}Part part=byNo.get(key);if(part==null){errors.add("Row "+excelRow+": Part No "+no+" was not found.");continue;}
    if(!type.isBlank()){if(!allowedTypes.contains(type)){errors.add("Row "+excelRow+": invalid Component Type "+type+".");continue;}part.setComponentType(type);}
    if(!mode.isBlank()){if(!allowedModes.contains(mode)){errors.add("Row "+excelRow+": Preferred Supply Mode must be SUPPLIER or IN_HOUSE.");continue;}part.setPreferredSupplyMode(mode);}
    if("PURCHASED".equals(part.getComponentType()))part.setPreferredSupplyMode("SUPPLIER");else if("MANUFACTURED".equals(part.getComponentType())||"SUB_ASSEMBLY".equals(part.getComponentType()))part.setPreferredSupplyMode("IN_HOUSE");
    parts.save(part);updated++;
   }
  }catch(Exception ex){ra.addFlashAttribute("error","Could not read the Excel file: "+ex.getMessage());return "redirect:/parts";}
  if(!errors.isEmpty())ra.addFlashAttribute("error","Updated "+updated+" part(s). Some rows need correction: "+String.join(" | ",errors.subList(0,Math.min(errors.size(),8))));else ra.addFlashAttribute("message","Successfully classified "+updated+" part(s). Existing stock and BOM records were not changed.");
  return "redirect:/parts";
 }
 @GetMapping("/parts/new") public String newPart(Model m){m.addAttribute("part",new Part());m.addAttribute("componentTypes",List.of("UNCLASSIFIED","PURCHASED","MANUFACTURED","SUB_ASSEMBLY"));return "part-form";}
 @PostMapping("/parts/save") public String savePart(@ModelAttribute Part p,RedirectAttributes ra){parts.save(p);ra.addFlashAttribute("message","Part saved successfully.");return "redirect:/parts";}
 @GetMapping("/parts/{id}/edit") public String editPart(@PathVariable Long id,Model m){m.addAttribute("part",parts.findById(id).orElseThrow());m.addAttribute("componentTypes",List.of("UNCLASSIFIED","PURCHASED","MANUFACTURED","SUB_ASSEMBLY"));return "part-form";}
 @PostMapping("/parts/{id}/delete") public String deletePart(@PathVariable Long id){parts.deleteById(id);return "redirect:/parts";}
 @GetMapping("/materials") public String materials(Model m){m.addAttribute("materials",materials.findAll());return "materials";}
 @GetMapping("/materials/new") public String newMaterial(Model m){m.addAttribute("material",new Material());return "material-form";}
 @PostMapping("/materials/save") public String saveMaterial(@ModelAttribute Material x){materials.save(x);return "redirect:/materials";}
 @GetMapping("/materials/{id}/edit") public String editMaterial(@PathVariable Long id,Model m){m.addAttribute("material",materials.findById(id).orElseThrow());return "material-form";}
 @PostMapping("/materials/{id}/delete") public String deleteMaterial(@PathVariable Long id){materials.deleteById(id);return "redirect:/materials";}
 @GetMapping("/procurement") public String procurement(Model m){
  List<Material> all=materials.findAll();
  m.addAttribute("materials",all);
  m.addAttribute("lowStock",all.stream().filter(x->x.getStockQty()!=null && x.getReorderLevel()!=null && x.getStockQty().compareTo(x.getReorderLevel())<=0).toList());
  m.addAttribute("materialCount",all.size()); return "procurement";
 }
 @GetMapping("/quality") public String quality(Model m){
  List<WorkOrder> all=orders.findAll();
  m.addAttribute("orders",all.stream().filter(o->o.getCurrentStage()!=null && (o.getCurrentStage().equals("Quality Inspection") || o.getCurrentStage().equals("Final Assembly"))).toList());
  m.addAttribute("allOrders",all); m.addAttribute("logs",logs.findAll().stream().filter(l->"Quality Inspection".equals(l.getStage())).toList()); return "quality";
 }
 @GetMapping("/finishing") public String finishing(Model m){
  List<WorkOrder> all=orders.findAll();
  m.addAttribute("orders",all.stream().filter(o->o.getCurrentStage()!=null && List.of("Painting","Tagging","Finished Goods").contains(o.getCurrentStage())).toList());
  m.addAttribute("allOrders",all); m.addAttribute("logs",logs.findAll().stream().filter(l->List.of("Painting","Tagging").contains(l.getStage())).toList()); return "finishing";
 }

 @GetMapping("/bom") public String bomList(Model m){m.addAttribute("boms",boms.findAll());m.addAttribute("bomCounts",bomItems.findAll());return "bom";}
 @GetMapping("/bom/new") public String newBom(Model m){m.addAttribute("bom",new ProductBom());return "bom-form";}
 @PostMapping("/bom/save") public String saveBom(@ModelAttribute ProductBom b){boms.save(b);return "redirect:/bom";}
 @GetMapping("/bom/{id}") public String bomDetail(@PathVariable Long id,Model m){ProductBom b=boms.findById(id).orElseThrow();m.addAttribute("bom",b);m.addAttribute("items",bomItems.findByBomIdOrderByPartNameAsc(id));m.addAttribute("parts",parts.findAll());m.addAttribute("item",new BomItem());return "bom-detail";}
 @PostMapping("/bom/{id}/items") public String addBomItem(@PathVariable Long id,@RequestParam Long partId,@RequestParam java.math.BigDecimal quantityPerUnit,@RequestParam(defaultValue="Nos") String unit,@RequestParam(required=false) String notes,RedirectAttributes ra){if(quantityPerUnit==null||quantityPerUnit.compareTo(BigDecimal.ZERO)<=0){ra.addFlashAttribute("error","Quantity per plough must be greater than zero.");return "redirect:/bom/"+id;}if(bomItems.existsByBomIdAndPartId(id,partId)){ra.addFlashAttribute("error","This part is already included in the BOM. Edit the existing line instead of adding a duplicate.");return "redirect:/bom/"+id;}Part p=parts.findById(partId).orElseThrow();BomItem i=new BomItem();i.setBomId(id);i.setPartId(partId);i.setPartNo(p.getPartNo());i.setPartName(p.getName());i.setQuantityPerUnit(quantityPerUnit);i.setUnit(unit);i.setNotes(notes);bomItems.save(i);return "redirect:/bom/"+id;}
 @PostMapping("/bom/{bomId}/items/{itemId}/delete") public String deleteBomItem(@PathVariable Long bomId,@PathVariable Long itemId){bomItems.deleteById(itemId);return "redirect:/bom/"+bomId;}
 @GetMapping("/manufacturing-bom") public String manufacturingBomList(Model m){m.addAttribute("parts",parts.findAll().stream().filter(p->List.of("MANUFACTURED","SUB_ASSEMBLY").contains(p.getComponentType())).toList());m.addAttribute("manufacturingBoms",manufacturingBoms.findAll());return "manufacturing-bom";}
 @GetMapping("/manufacturing-bom/{partId}") public String manufacturingBomDetail(@PathVariable Long partId,Model m){Part p=parts.findById(partId).orElseThrow();ManufacturingBom b=manufacturingBoms.findByPartId(partId).orElseGet(()->{ManufacturingBom x=new ManufacturingBom();x.setPartId(partId);return manufacturingBoms.save(x);});m.addAttribute("part",p);m.addAttribute("bom",b);m.addAttribute("materials",materials.findAll());m.addAttribute("parts",parts.findAll());m.addAttribute("items",manufacturingBomItems.findByManufacturingBomIdOrderById(b.getId()));m.addAttribute("operations",manufacturingOperations.findByManufacturingBomIdOrderBySequenceNo(b.getId()));return "manufacturing-bom-detail";}
 @PostMapping("/manufacturing-bom/{partId}/materials") public String addManufacturingMaterial(@PathVariable Long partId,@RequestParam Long materialId,@RequestParam BigDecimal quantity,@RequestParam(defaultValue="Kg") String unit,RedirectAttributes ra){ManufacturingBom b=manufacturingBoms.findByPartId(partId).orElseThrow();if(manufacturingBomItems.existsByManufacturingBomIdAndMaterialId(b.getId(),materialId)){ra.addFlashAttribute("error","This raw material is already listed in the recipe. Remove or revise the existing line instead of duplicating it.");return "redirect:/manufacturing-bom/"+partId;}if(quantity==null||quantity.signum()<=0){ra.addFlashAttribute("error","Quantity per component must be greater than zero.");return "redirect:/manufacturing-bom/"+partId;}ManufacturingBomItem i=new ManufacturingBomItem();i.setManufacturingBomId(b.getId());i.setMaterialId(materialId);i.setQuantityPerComponent(quantity);i.setUnit(unit);manufacturingBomItems.save(i);return "redirect:/manufacturing-bom/"+partId;}
 @PostMapping("/manufacturing-bom/{partId}/operations") public String addManufacturingOperation(@PathVariable Long partId,@RequestParam Integer sequenceNo,@RequestParam String operationName,@RequestParam(required=false) String workCenter,@RequestParam(required=false) String instructions){ManufacturingBom b=manufacturingBoms.findByPartId(partId).orElseThrow();ManufacturingOperation o=new ManufacturingOperation();o.setManufacturingBomId(b.getId());o.setSequenceNo(sequenceNo);o.setOperationName(operationName);o.setWorkCenter(workCenter);o.setInstructions(instructions);manufacturingOperations.save(o);return "redirect:/manufacturing-bom/"+partId;}
 @PostMapping("/manufacturing-bom/materials/{id}/delete") public String deleteManufacturingMaterial(@PathVariable Long id){ManufacturingBomItem i=manufacturingBomItems.findById(id).orElseThrow();Long partId=manufacturingBoms.findById(i.getManufacturingBomId()).orElseThrow().getPartId();manufacturingBomItems.delete(i);return "redirect:/manufacturing-bom/"+partId;}
 @PostMapping("/manufacturing-bom/operations/{id}/delete") public String deleteManufacturingOperation(@PathVariable Long id){ManufacturingOperation o=manufacturingOperations.findById(id).orElseThrow();Long partId=manufacturingBoms.findById(o.getManufacturingBomId()).orElseThrow().getPartId();manufacturingOperations.delete(o);return "redirect:/manufacturing-bom/"+partId;}
 @GetMapping("/production") public String production(Model m){m.addAttribute("orders",orders.findAll());return "production";}
 @GetMapping("/production/new") public String newOrder(Model m){WorkOrder o=new WorkOrder();o.setOrderNo("WO-"+(System.currentTimeMillis()%1000000));o.setTargetDate(LocalDate.now().plusDays(14));m.addAttribute("order",o);return "order-form";}
 @PostMapping("/production/save") public String saveOrder(@ModelAttribute WorkOrder o){if(o.getStatus()==null)o.setStatus("Planning");orders.save(o);return "redirect:/production";}
 @GetMapping("/production/{id}") public String orderDetail(@PathVariable Long id,Model m){WorkOrder o=orders.findById(id).orElseThrow();m.addAttribute("order",o);m.addAttribute("stages",STAGES);m.addAttribute("logs",logs.findByWorkOrderIdOrderByUpdatedAtDesc(id));
  var bom=boms.findByProductModelIgnoreCase(o.getProductModel()==null?"":o.getProductModel());
  List<BomItem> requirements=bom.map(x->bomItems.findByBomIdOrderByPartNameAsc(x.getId())).orElse(List.of());
  m.addAttribute("bom",bom.orElse(null));m.addAttribute("requirements",requirements);
  Map<Long,java.math.BigDecimal> requiredQty=new HashMap<>();
  for(BomItem bi:requirements) requiredQty.put(bi.getId(),bi.getQuantityPerUnit().multiply(java.math.BigDecimal.valueOf(o.getPlannedQty()==null?0:o.getPlannedQty())));
  m.addAttribute("requiredQty",requiredQty);
  List<MaterialReservation> orderReservations=reservations.findByWorkOrderIdOrderByPartNameAsc(id);
  Map<Long,BigDecimal> ownReservedByPart=new HashMap<>();for(MaterialReservation r:orderReservations)if("RESERVED".equals(r.getStatus()))ownReservedByPart.merge(r.getPartId(),r.getReservedQty()==null?BigDecimal.ZERO:r.getReservedQty(),BigDecimal::add);
  List<MaterialIssue> orderIssues=issues.findByWorkOrderIdOrderByIssuedAtDesc(id);Map<Long,BigDecimal> issuedByPart=new HashMap<>();for(MaterialIssue issue:orderIssues)for(MaterialIssueLine line:issueLines.findByIssueId(issue.getId()))issuedByPart.merge(line.getPartId(),line.getIssuedQty()==null?BigDecimal.ZERO:line.getIssuedQty(),BigDecimal::add);
  List<StockCheckRow> stockRows=new ArrayList<>();
  for(BomItem bi:requirements){BigDecimal req=requiredQty.get(bi.getId());PartStock ps=partStocks.findByPartId(bi.getPartId()).orElse(null);BigDecimal on=ps==null||ps.getOnHandQty()==null?BigDecimal.ZERO:ps.getOnHandQty();BigDecimal res=ps==null||ps.getReservedQty()==null?BigDecimal.ZERO:ps.getReservedQty();BigDecimal av=on.subtract(res);BigDecimal own=ownReservedByPart.getOrDefault(bi.getPartId(),BigDecimal.ZERO);BigDecimal issued=issuedByPart.getOrDefault(bi.getPartId(),BigDecimal.ZERO);stockRows.add(new StockCheckRow(bi,req,on,res,av,own,issued,bi.getUnit(),ps==null?bi.getUnit():ps.getUnit()));}
  m.addAttribute("stockRows",stockRows);m.addAttribute("reservations",orderReservations);m.addAttribute("issues",orderIssues);
  m.addAttribute("hasActiveReservation",reservations.existsByWorkOrderIdAndStatus(id,"RESERVED"));
  Map<Long,List<MaterialIssueLine>> issueLineMap=new HashMap<>();for(MaterialIssue issue:issues.findByWorkOrderIdOrderByIssuedAtDesc(id))issueLineMap.put(issue.getId(),issueLines.findByIssueId(issue.getId()));m.addAttribute("issueLineMap",issueLineMap);
  return "order-detail";}
 @GetMapping("/material-planning") public String materialPlanning(Model m){
  List<MaterialPlanningRow> rows=new ArrayList<>(); int totalShortageLines=0; int ordersWithoutBom=0;
  for(WorkOrder o:orders.findAll()){
   if("Completed".equalsIgnoreCase(o.getStatus())) continue;
   var bom=boms.findByProductModelIgnoreCase(o.getProductModel()==null?"":o.getProductModel());
   if(bom.isEmpty()){ordersWithoutBom++;rows.add(new MaterialPlanningRow(o,0,0,false,reservations.existsByWorkOrderIdAndStatus(o.getId(),"RESERVED"),!issues.findByWorkOrderIdOrderByIssuedAtDesc(o.getId()).isEmpty()));continue;}
   List<BomItem> lines=bomItems.findByBomIdOrderByPartNameAsc(bom.get().getId()); int shortages=0;
   Map<Long,BigDecimal> ownReserved=new HashMap<>();for(MaterialReservation rr:reservations.findByWorkOrderIdOrderByPartNameAsc(o.getId()))if("RESERVED".equals(rr.getStatus()))ownReserved.merge(rr.getPartId(),rr.getReservedQty()==null?BigDecimal.ZERO:rr.getReservedQty(),BigDecimal::add);
   List<MaterialIssue> orderIssues=issues.findByWorkOrderIdOrderByIssuedAtDesc(o.getId());Map<Long,BigDecimal> issuedByPart=new HashMap<>();for(MaterialIssue issue:orderIssues)for(MaterialIssueLine line:issueLines.findByIssueId(issue.getId()))issuedByPart.merge(line.getPartId(),line.getIssuedQty()==null?BigDecimal.ZERO:line.getIssuedQty(),BigDecimal::add);
   for(BomItem bi:lines){BigDecimal req=bi.getQuantityPerUnit().multiply(BigDecimal.valueOf(o.getPlannedQty()==null?0:o.getPlannedQty()));PartStock st=partStocks.findByPartId(bi.getPartId()).orElse(null);BigDecimal available=st==null?BigDecimal.ZERO:st.getAvailableQty().add(ownReserved.getOrDefault(bi.getPartId(),BigDecimal.ZERO)).add(issuedByPart.getOrDefault(bi.getPartId(),BigDecimal.ZERO));boolean unitMismatch=st!=null&&st.getUnit()!=null&&bi.getUnit()!=null&&!st.getUnit().equalsIgnoreCase(bi.getUnit());if(unitMismatch||available.compareTo(req)<0)shortages++;}
   totalShortageLines+=shortages;rows.add(new MaterialPlanningRow(o,lines.size(),shortages,true,reservations.existsByWorkOrderIdAndStatus(o.getId(),"RESERVED"),!orderIssues.isEmpty()));
  }
  m.addAttribute("rows",rows);m.addAttribute("totalOrders",rows.size());m.addAttribute("totalShortageLines",totalShortageLines);m.addAttribute("ordersWithoutBom",ordersWithoutBom);return "material-planning";
 }
 @GetMapping("/inventory") public String partInventory(Model m){List<Part> allParts=parts.findAll();Map<Long,Part> partMap=new HashMap<>();for(Part p:allParts)partMap.put(p.getId(),p);m.addAttribute("parts",allParts);m.addAttribute("partMap",partMap);m.addAttribute("stocks",partStocks.findAll());return "inventory";}
 @PostMapping("/inventory/stock") @Transactional public String savePartStock(@RequestParam Long partId,@RequestParam BigDecimal onHandQty,@RequestParam(defaultValue="Nos") String unit,@RequestParam(required=false) String location,RedirectAttributes ra){
  if(onHandQty==null||onHandQty.compareTo(BigDecimal.ZERO)<0){ra.addFlashAttribute("error","On-hand stock cannot be negative.");return "redirect:/inventory";}
  Part p=parts.findById(partId).orElseThrow();PartStock st=partStocks.findByPartId(partId).orElseGet(PartStock::new);
  if(st.getId()!=null && onHandQty.compareTo(st.getReservedQty()==null?BigDecimal.ZERO:st.getReservedQty())<0){ra.addFlashAttribute("error","Physical stock cannot be set below the quantity already reserved.");return "redirect:/inventory";}
  st.setPartId(p.getId());st.setOnHandQty(onHandQty);st.setUnit(unit);st.setLocation(location);partStocks.save(st);ra.addFlashAttribute("message","Component stock balance updated.");return "redirect:/inventory";
 }
 @PostMapping("/inventory/import") @Transactional public String importComponentStock(@RequestParam("file") MultipartFile file,RedirectAttributes ra){
  if(file==null||file.isEmpty()){ra.addFlashAttribute("error","Choose the completed Component Inventory Excel template first.");return "redirect:/inventory";}
  String filename=file.getOriginalFilename()==null?"":file.getOriginalFilename().toLowerCase(Locale.ROOT);
  if(!filename.endsWith(".xlsx")){ra.addFlashAttribute("error","Please upload an .xlsx Excel workbook using the HM Agro template.");return "redirect:/inventory";}
  List<String> errors=new ArrayList<>();List<StockImportRow> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
  Map<String,Part> partByNo=new HashMap<>();for(Part p:parts.findAll())if(p.getPartNo()!=null)partByNo.put(p.getPartNo().trim().toUpperCase(Locale.ROOT),p);
  Set<String> allowedUnits=Set.of("Nos","Set","Pair","Kg","Gram","Meter","Feet","Litre");
  try(InputStream in=file.getInputStream();Workbook wb=WorkbookFactory.create(in)){
   Sheet sheet=wb.getSheet("Inventory Upload");if(sheet==null)sheet=wb.getNumberOfSheets()>0?wb.getSheetAt(0):null;
   if(sheet==null){ra.addFlashAttribute("error","The workbook does not contain an Inventory Upload sheet.");return "redirect:/inventory";}
   DataFormatter fmt=new DataFormatter();Row header=sheet.getRow(0);Map<String,Integer> cols=new HashMap<>();
   if(header!=null)for(Cell c:header){String h=fmt.formatCellValue(c).trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","");if(!h.isBlank())cols.put(h,c.getColumnIndex());}
   Integer partNoCol=cols.get("partno"),qtyCol=cols.get("physicalqty"),unitCol=cols.get("unit"),locCol=cols.get("location"),nameCol=cols.get("partname");
   if(partNoCol==null||qtyCol==null||unitCol==null){ra.addFlashAttribute("error","Required headers are missing. Use the template headers: Part No, Part Name, Physical Qty, Unit, Location.");return "redirect:/inventory";}
   for(int ri=1;ri<=sheet.getLastRowNum();ri++){
    Row r=sheet.getRow(ri);if(r==null)continue;
    String partNo=cell(fmt,r,partNoCol),qtyText=cell(fmt,r,qtyCol),unit=cell(fmt,r,unitCol),location=locCol==null?"":cell(fmt,r,locCol),partName=nameCol==null?"":cell(fmt,r,nameCol);
    if(partNo.isBlank()&&qtyText.isBlank()&&unit.isBlank()&&location.isBlank()&&partName.isBlank())continue;
    int excelRow=ri+1;String key=partNo.trim().toUpperCase(Locale.ROOT);
    if(key.isBlank()){errors.add("Row "+excelRow+": Part No is required.");continue;}
    if(!seen.add(key)){errors.add("Row "+excelRow+": duplicate Part No "+partNo+" in this file.");continue;}
    Part part=partByNo.get(key);if(part==null){errors.add("Row "+excelRow+": Part No "+partNo+" was not found in Parts Master.");continue;}
    BigDecimal qty;try{qty=new BigDecimal(qtyText.trim().replace(",",""));}catch(Exception ex){errors.add("Row "+excelRow+": Physical Qty must be a valid number.");continue;}
    if(qty.compareTo(BigDecimal.ZERO)<0){errors.add("Row "+excelRow+": Physical Qty cannot be negative.");continue;}
    if(unit.isBlank()||allowedUnits.stream().noneMatch(u->u.equalsIgnoreCase(unit.trim()))){errors.add("Row "+excelRow+": Unit must be one of "+String.join(", ",allowedUnits)+".");continue;}
    PartStock existing=partStocks.findByPartId(part.getId()).orElse(null);BigDecimal reserved=existing==null||existing.getReservedQty()==null?BigDecimal.ZERO:existing.getReservedQty();
    if(qty.compareTo(reserved)<0){errors.add("Row "+excelRow+": quantity for "+partNo+" is below its reserved quantity ("+reserved+").");continue;}
    if(existing!=null&&reserved.compareTo(BigDecimal.ZERO)>0&&existing.getUnit()!=null&&!existing.getUnit().equalsIgnoreCase(unit.trim())){errors.add("Row "+excelRow+": unit for "+partNo+" cannot change while stock is reserved.");continue;}
    rows.add(new StockImportRow(part,qty,unit.trim(),location.trim()));
   }
   if(rows.isEmpty()&&errors.isEmpty()){ra.addFlashAttribute("error","No inventory rows found. Add records below the header row and upload again.");return "redirect:/inventory";}
  }catch(Exception ex){ra.addFlashAttribute("error","Could not read the Excel file. Use the supplied .xlsx template and check that it is not password-protected.");return "redirect:/inventory";}
  if(!errors.isEmpty()){ra.addFlashAttribute("error","Import cancelled — no stock balances were changed. "+String.join(" | ",errors));return "redirect:/inventory";}
  for(StockImportRow row:rows){PartStock st=partStocks.findByPartId(row.part().getId()).orElseGet(PartStock::new);st.setPartId(row.part().getId());st.setOnHandQty(row.qty());st.setUnit(row.unit());st.setLocation(row.location());partStocks.save(st);}
  ra.addFlashAttribute("message","Excel import completed. "+rows.size()+" component stock balances were saved. Existing balances were replaced with the physical quantities in the file; reserved quantities were preserved.");return "redirect:/inventory";
 }
 private static String cell(DataFormatter fmt,Row row,Integer col){if(col==null)return "";Cell c=row.getCell(col,Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);return c==null?"":fmt.formatCellValue(c).trim();}
 private record StockImportRow(Part part,BigDecimal qty,String unit,String location){}
 @PostMapping("/production/{id}/reserve") @Transactional public String reserveMaterials(@PathVariable Long id,RedirectAttributes ra){
  WorkOrder o=orders.findById(id).orElseThrow();var bom=boms.findByProductModelIgnoreCase(o.getProductModel()==null?"":o.getProductModel());
  if(bom.isEmpty()){ra.addFlashAttribute("error","No BOM is linked to this production order.");return "redirect:/production/"+id;}
  if(reservations.existsByWorkOrderIdAndStatus(id,"RESERVED")){ra.addFlashAttribute("error","Materials are already reserved for this order.");return "redirect:/production/"+id;}
  if(!issues.findByWorkOrderIdOrderByIssuedAtDesc(id).isEmpty()){ra.addFlashAttribute("error","Materials have already been issued for this order. A second full reservation is blocked to prevent duplicate issue.");return "redirect:/production/"+id;}
  List<BomItem> lines=bomItems.findByBomIdOrderByPartNameAsc(bom.get().getId());if(lines.isEmpty()){ra.addFlashAttribute("error","The linked BOM has no component lines.");return "redirect:/production/"+id;}
  Map<Long,BigDecimal> requiredByPart=new LinkedHashMap<>();Map<Long,BomItem> representative=new LinkedHashMap<>();
  for(BomItem bi:lines){requiredByPart.merge(bi.getPartId(),bi.getQuantityPerUnit().multiply(BigDecimal.valueOf(o.getPlannedQty()==null?0:o.getPlannedQty())),BigDecimal::add);representative.putIfAbsent(bi.getPartId(),bi);}
  List<String> shortages=new ArrayList<>();
  for(Long partId:requiredByPart.keySet()){
   BomItem bi=representative.get(partId);BigDecimal req=requiredByPart.get(partId);PartStock st=partStocks.findByPartId(partId).orElse(null);BigDecimal av=st==null?BigDecimal.ZERO:st.getAvailableQty();
   if(st!=null && st.getUnit()!=null && bi.getUnit()!=null && !st.getUnit().equalsIgnoreCase(bi.getUnit())) shortages.add(bi.getPartNo()+" unit mismatch (stock: "+st.getUnit()+", BOM: "+bi.getUnit()+")");
   else if(av.compareTo(req)<0)shortages.add(bi.getPartNo()+" short by "+req.subtract(av)+" "+bi.getUnit());
  }
  if(!shortages.isEmpty()){ra.addFlashAttribute("error","Reservation not created. Resolve these issues first: "+String.join("; ",shortages)+".");return "redirect:/production/"+id;}
  for(Long partId:requiredByPart.keySet()){
   BomItem bi=representative.get(partId);BigDecimal req=requiredByPart.get(partId);PartStock st=partStocks.findByPartId(partId).orElseThrow();st.setReservedQty((st.getReservedQty()==null?BigDecimal.ZERO:st.getReservedQty()).add(req));partStocks.save(st);
   MaterialReservation r=new MaterialReservation();r.setWorkOrderId(id);r.setPartId(partId);r.setPartNo(bi.getPartNo());r.setPartName(bi.getPartName());r.setUnit(bi.getUnit());r.setRequiredQty(req);r.setReservedQty(req);r.setStatus("RESERVED");reservations.save(r);
  }
  ra.addFlashAttribute("message","All BOM components have been reserved for this production order.");return "redirect:/production/"+id;
 }
 @PostMapping("/production/{id}/issue") @Transactional public String issueMaterials(@PathVariable Long id,@RequestParam(required=false) String issuedBy,@RequestParam(required=false) String notes,RedirectAttributes ra){
  List<MaterialReservation> active=reservations.findByWorkOrderIdOrderByPartNameAsc(id).stream().filter(r->"RESERVED".equals(r.getStatus())&&r.getReservedQty().compareTo(BigDecimal.ZERO)>0).toList();
  if(active.isEmpty()){ra.addFlashAttribute("error","There are no reserved components available to issue.");return "redirect:/production/"+id;}
  for(MaterialReservation r:active){PartStock st=partStocks.findByPartId(r.getPartId()).orElse(null);BigDecimal qty=r.getReservedQty();if(st==null||st.getOnHandQty()==null||st.getOnHandQty().compareTo(qty)<0||(st.getReservedQty()==null?BigDecimal.ZERO:st.getReservedQty()).compareTo(qty)<0){ra.addFlashAttribute("error","Stock balance changed; no material was issued. Refresh and reconcile component inventory.");return "redirect:/production/"+id;}}
  MaterialIssue issue=new MaterialIssue();issue.setWorkOrderId(id);issue.setIssueNo("MI-"+(System.currentTimeMillis()%100000000));issue.setIssuedBy(issuedBy);issue.setNotes(notes);issues.save(issue);
  for(MaterialReservation r:active){PartStock st=partStocks.findByPartId(r.getPartId()).orElseThrow();BigDecimal qty=r.getReservedQty();st.setOnHandQty(st.getOnHandQty().subtract(qty));st.setReservedQty((st.getReservedQty()==null?BigDecimal.ZERO:st.getReservedQty()).subtract(qty));partStocks.save(st);MaterialIssueLine line=new MaterialIssueLine();line.setIssueId(issue.getId());line.setPartId(r.getPartId());line.setPartNo(r.getPartNo());line.setPartName(r.getPartName());line.setUnit(r.getUnit());line.setIssuedQty(qty);issueLines.save(line);r.setStatus("ISSUED");r.setReservedQty(BigDecimal.ZERO);reservations.save(r);}
  ra.addFlashAttribute("message","Material issue "+issue.getIssueNo()+" recorded. Issued quantities have been deducted from component stock.");return "redirect:/production/"+id;
 }
 @PostMapping("/production/{id}/stage") public String updateStage(@PathVariable Long id,@RequestParam String stage,@RequestParam String status,@RequestParam(required=false) Integer quantity,@RequestParam(required=false) String assignedTo,@RequestParam(required=false) String remarks){
  WorkOrder o=orders.findById(id).orElseThrow();o.setCurrentStage(stage);
  if("Completed".equals(status) && "Tagging".equals(stage)){o.setStatus("Completed");o.setCompletedQty(o.getPlannedQty());}
  else if(!"Completed".equals(o.getStatus()))o.setStatus("In Progress");
  orders.save(o); StageLog log=new StageLog();log.setWorkOrderId(id);log.setStage(stage);log.setStatus(status);log.setQuantity(quantity);log.setAssignedTo(assignedTo);log.setRemarks(remarks);logs.save(log);
  return "redirect:/production/"+id;
 }
}
