package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PartRepository extends JpaRepository<Part,Long> {
 Optional<Part> findByPartNo(String partNo);
 long countByCategory(String category);
 List<Part> findByNameContainingIgnoreCaseOrPartNoContainingIgnoreCase(String name,String partNo);
}
