package com.example.controller;

import com.example.entity.Company;
import com.example.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    /**
     * 获取所有公司列表
     * @return 公司列表
     */
    @GetMapping
    public ResponseEntity<List<Company>> getAllCompanies() {
        try {
            List<Company> companies = companyService.getAllCompanies();

            if (companies.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(companies, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 根据ID获取公司详情
     * @param id 公司ID
     * @return 公司详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Company> getCompanyById(@PathVariable("id") Integer id) {
        Optional<Company> companyData = companyService.getCompanyById(id);

        return companyData.map(company -> new ResponseEntity<>(company, HttpStatus.OK)).orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * 创建新公司
     * @param company 公司信息
     * @return 创建的公司信息
     */
    @PostMapping
    public ResponseEntity<Company> createCompany( @RequestBody Company company) {
        try {
            Company newCompany = companyService.createCompany(company);
            return new ResponseEntity<>(newCompany, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 更新公司信息
     * @param id 公司ID
     * @param company 更新的公司信息
     * @return 更新后的公司信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<Company> updateCompany(
            @PathVariable("id") Integer id,
            @RequestBody @Valid Company company) {

        try {
            Company updatedCompany = companyService.updateCompany(id, company);

            if (updatedCompany != null) {
                return new ResponseEntity<>(updatedCompany, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 删除公司
     * @param id 公司ID
     * @return 无内容响应
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteCompany(@PathVariable("id") Integer id) {
        try {
            boolean deleted = companyService.deleteCompany(id);

            if (deleted) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 根据名称查找公司
     * @param name 公司名称
     * @return 公司列表
     */
    @GetMapping("/search")
    public ResponseEntity<List<Company>> findCompaniesByName(@RequestParam(required = false) String name) {
        try {
            List<Company> companies = companyService.findCompaniesByName(name);

            if (companies.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(companies, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    // CompanyController.java 中添加批量导入接口
    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> batchImportCompanies(@RequestBody List<Company> companies) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        for (Company company : companies) {
            try {
                companyService.createCompany(company);
                successCount++;
            } catch (Exception e) {
                errors.add(company.getName() + ": " + e.getMessage());
            }
        }
        result.put("successCount", successCount);
        result.put("failureCount", companies.size() - successCount);
        result.put("errors", errors);
        return ResponseEntity.ok(result);
    }

}