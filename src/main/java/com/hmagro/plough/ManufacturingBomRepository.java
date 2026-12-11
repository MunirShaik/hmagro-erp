package com.hmagro.plough; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface ManufacturingBomRepository extends JpaRepository<ManufacturingBom,Long>{ Optional<ManufacturingBom> findByPartId(Long partId); }
