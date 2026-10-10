package com.example.shinsei.repository;

import com.example.shinsei.entity.Employee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // 一覧で部署名も表示するため、部署を一緒に取得する（社員ごとに部署を取りに行く「N+1」を避ける）
    // 氏名の部分一致（LIKE '%…%'）。name が空文字なら全員が当てはまる（F02）
    @EntityGraph(attributePaths = "department")
    List<Employee> findByNameContainingOrderByEmployeeCodeAsc(String name);

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findWithDepartmentById(Long id);

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);
}
