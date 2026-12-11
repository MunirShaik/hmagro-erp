package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface MaterialIssueLineRepository extends JpaRepository<MaterialIssueLine,Long> { List<MaterialIssueLine> findByIssueId(Long issueId); }
