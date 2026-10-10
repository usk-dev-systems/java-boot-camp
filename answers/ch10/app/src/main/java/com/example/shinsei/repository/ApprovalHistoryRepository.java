package com.example.shinsei.repository;

import com.example.shinsei.entity.ApprovalHistory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {

    @EntityGraph(attributePaths = "actor")
    List<ApprovalHistory> findByApprovalRequestIdOrderByActedAtAsc(Long approvalRequestId);
}
