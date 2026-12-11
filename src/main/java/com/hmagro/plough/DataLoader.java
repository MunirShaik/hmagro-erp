package com.hmagro.plough;
import org.springframework.boot.CommandLineRunner; import org.springframework.stereotype.Component;
import org.springframework.core.io.ClassPathResource; import org.apache.commons.csv.*;
import java.io.*; import java.nio.charset.StandardCharsets;
@Component
public class DataLoader implements CommandLineRunner {
 private final PartRepository parts;
 public DataLoader(PartRepository parts){this.parts=parts;}
 @Override public void run(String... args) throws Exception {
  if(parts.count()>0) return;
  try(Reader r=new InputStreamReader(new ClassPathResource("data/plough-parts.csv").getInputStream(),StandardCharsets.UTF_8);
      CSVParser parser=CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build().parse(r)){
   for(CSVRecord row:parser){
    Part p=new Part(); p.setName(row.get("PART NAME")); p.setPartNo(row.get("Part No"));
    p.setPartCode(row.get("Part Code")); p.setSubCategory(row.get("Sub_Category"));
    p.setCategory(row.get("Category")); p.setCategoryCode(row.get("Code"));
    p.setInternalCode(row.get("Internal Code")); parts.save(p);
   }
  }
 }
}
