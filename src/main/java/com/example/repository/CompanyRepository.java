package com.example.repository;

import com.example.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {
    // 可以根据需要添加自定义查询方法
    Company findByName(String name);
    List<Company> findByNameContainingIgnoreCase(String name);
}