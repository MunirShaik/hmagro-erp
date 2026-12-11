package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface MaterialReservationRepository extends JpaRepository<MaterialReservation,Long> {
 List<MaterialReservation> findByWorkOrderIdOrderByPartNameAsc(Long workOrderId);
 boolean existsByWorkOrderIdAndStatus(Long workOrderId,String status);
}
