package com.example.shinsei.repository;

import com.example.shinsei.entity.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findAllByOrderByCodeAsc();

    boolean existsByCode(String code);

    // 更新のとき、自分以外に同じ部署コードがあるか
    boolean existsByCodeAndIdNot(String code, Long id);
}
