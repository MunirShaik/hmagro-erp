package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StageLogRepository extends JpaRepository<StageLog,Long> {
 List<StageLog> findByWorkOrderIdOrderByUpdatedAtDesc(Long workOrderId);
}
