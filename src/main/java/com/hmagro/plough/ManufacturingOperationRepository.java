package com.hmagro.plough; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ManufacturingOperationRepository extends JpaRepository<ManufacturingOperation,Long>{ List<ManufacturingOperation> findByManufacturingBomIdOrderBySequenceNo(Long id); }
