package com.example.shinsei.repository;

import com.example.shinsei.entity.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // 部署の一覧は、どの画面でも部署コードの順に並べる（画面ごとに並び順が変わらないように）
    List<Department> findAllByOrderByCodeAsc();
}
