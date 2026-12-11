package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PartStockRepository extends JpaRepository<PartStock,Long> { Optional<PartStock> findByPartId(Long partId); }
