package com.example.shinsei.repository;

import com.example.shinsei.entity.Employee;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // 一覧で部署名も表示するため、部署を一緒に取得する（社員ごとに部署を取りに行く「N+1」を避ける）
    @EntityGraph(attributePaths = "department")
    Page<Employee> findByNameContainingOrderByEmployeeCodeAsc(String name, Pageable pageable);

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findWithDepartmentById(Long id);

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);

    // 部署を削除する前に、所属する社員がいるか確かめる（04-business-rules.md R-14）
    boolean existsByDepartmentId(Long departmentId);
}
