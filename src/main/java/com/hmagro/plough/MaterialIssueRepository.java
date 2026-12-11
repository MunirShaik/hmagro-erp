package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface MaterialIssueRepository extends JpaRepository<MaterialIssue,Long> { List<MaterialIssue> findByWorkOrderIdOrderByIssuedAtDesc(Long workOrderId); }
