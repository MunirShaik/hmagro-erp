package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BomItemRepository extends JpaRepository<BomItem,Long> {
 List<BomItem> findByBomIdOrderByPartNameAsc(Long bomId);
 boolean existsByBomIdAndPartId(Long bomId, Long partId);
}
