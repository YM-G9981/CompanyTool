package com.example.controller;

import com.example.dto.BusinessContractImportDTO;
import com.example.dto.CreditContractImportDTO;
import com.example.entity.BusinessContract;
import com.example.entity.Category;
import com.example.entity.Company;
import com.example.entity.CreditContract;
import com.example.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/credit-contracts")
@Validated
public class CreditContractController {

    @Autowired
    private CreditContractService creditContractService;

    @Autowired
    private CreditContractExportService creditContractExportService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private BusinessContractService businessContractService;

    // 获取所有额度合同
    @GetMapping
    public ResponseEntity<List<CreditContract>> getAllCreditContracts() {
        try {
            List<CreditContract> contracts = creditContractService.getAllCreditContracts();

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据ID获取额度合同
    @GetMapping("/{id}")
    public ResponseEntity<CreditContract> getCreditContractById(@PathVariable("id") Integer id) {
        Optional<CreditContract> contractData = creditContractService.getCreditContractById(id);

        if (contractData.isPresent()) {
            return new ResponseEntity<>(contractData.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 创建额度合同
    @PostMapping
    public ResponseEntity<?> createCreditContract(@Valid @RequestBody CreditContract creditContract) {
        try {
            CreditContract newContract = creditContractService.createCreditContract(creditContract);
            return new ResponseEntity<>(newContract, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 更新额度合同
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCreditContract(
            @PathVariable("id") Integer id,
            @Valid @RequestBody CreditContract creditContract) {

        try {
            CreditContract updatedContract = creditContractService.updateCreditContract(id, creditContract);

            if (updatedContract != null) {
                return new ResponseEntity<>(updatedContract, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 删除额度合同
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteCreditContract(@PathVariable("id") Integer id) {
        try {
            boolean deleted = creditContractService.deleteCreditContract(id);

            if (deleted) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据公司ID获取额度合同
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<CreditContract>> getCreditContractsByCompanyId(@PathVariable("companyId") Integer companyId) {
        try {
            List<CreditContract> contracts = creditContractService.getCreditContractsByCompanyId(companyId);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 获取即将到期的合同
    @GetMapping("/expiring")
    public ResponseEntity<List<CreditContract>> getExpiringContracts(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        try {
            List<CreditContract> contracts = creditContractService.getExpiringContracts(from, to);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 获取需要年审的合同
    @GetMapping("/due-for-review")
    public ResponseEntity<List<CreditContract>> getContractsDueForReview(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        try {
            List<CreditContract> contracts = creditContractService.getContractsDueForReview(from, to);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据额度余额范围查找
    @GetMapping("/by-balance-range")
    public ResponseEntity<List<CreditContract>> getContractsByCreditBalanceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        try {
            List<CreditContract> contracts = creditContractService.getContractsByCreditBalanceRange(min, max);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 使用额度
    @PostMapping("/{id}/use-credit")
    public ResponseEntity<?> useCredit(
            @PathVariable("id") Integer id,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "false") boolean isExposure) {
        try {
            CreditContract contract = creditContractService.useCredit(id, amount, isExposure);
            return new ResponseEntity<>(contract, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 恢复额度
    @PostMapping("/{id}/restore-credit")
    public ResponseEntity<?> restoreCredit(
            @PathVariable("id") Integer id,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "false") boolean isExposure) {
        try {
            CreditContract contract = creditContractService.restoreCredit(id, amount, isExposure);
            return new ResponseEntity<>(contract, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    //导出单个额度合同
    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exportCreditContract(@PathVariable Integer id) {
        try {
            byte[] excelData = creditContractExportService.exportSingleCreditContractToExcel(id);

            CreditContract creditContract = creditContractService.getCreditContractById(id)
                    .orElseThrow(() -> new IllegalArgumentException("额度合同不存在"));

            String fileName = creditContract.getCompany().getName() + "_" +
                    creditContract.getContractNumber() + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(excelData);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    //导出所有额度合同
    @GetMapping("/export/all")
    public ResponseEntity<byte[]> exportAllCreditContracts() {
        try {
            byte[] excelData = creditContractExportService.exportAllCreditContractsToExcel();

            String fileName = "额度合同汇总_" +
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                    ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(excelData);

        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }// 在CreditContractController.java中添加导入接口
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importCreditContract(@RequestBody CreditContractImportDTO importData) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 处理公司 - 如果不存在则创建
            Company company = companyService.findByName(importData.getCreditContract().getCompanyName())
                    .orElseGet(() -> {
                        Company newCompany = new Company(importData.getCreditContract().getCompanyName());
                        return companyService.createCompany(newCompany);
                    });

            // 创建额度合同
            CreditContract creditContract = new CreditContract();
            creditContract.setCompany(company);
            creditContract.setContractNumber(importData.getCreditContract().getContractNumber());
            creditContract.setStartDate(importData.getCreditContract().getStartDate());
            creditContract.setEndDate(importData.getCreditContract().getEndDate());
            creditContract.setCreditAmount(importData.getCreditContract().getCreditAmount());
            creditContract.setExposureAmount(importData.getCreditContract().getExposureAmount());
            creditContract.setCreditBalance(importData.getCreditContract().getCreditBalance());
            creditContract.setExposureBalance(importData.getCreditContract().getExposureBalance());
            creditContract.setNextReviewDate(importData.getCreditContract().getNextReviewDate());

            CreditContract savedCreditContract = creditContractService.createCreditContract(creditContract);

            // 处理业务合同
            AtomicInteger createdCategories = new AtomicInteger();
            for (BusinessContractImportDTO businessContractDTO : importData.getBusinessContracts()) {
                // 处理分类 - 如果不存在则创建
                Category category = categoryService.findByName(businessContractDTO.getCategoryName())
                        .orElseGet(() -> {
                            Category newCategory = new Category(businessContractDTO.getCategoryName());
                            createdCategories.getAndIncrement();
                            return categoryService.createCategory(newCategory);
                        });

                // 创建业务合同
                BusinessContract businessContract = new BusinessContract();
                businessContract.setCreditContract(savedCreditContract);
                businessContract.setCategory(category);
                businessContract.setContractNumber(businessContractDTO.getContractNumber());
                businessContract.setStartDate(businessContractDTO.getStartDate());
                businessContract.setEndDate(businessContractDTO.getEndDate());
                businessContract.setBusinessAmount(businessContractDTO.getBusinessAmount());
                businessContract.setExposureAmount(businessContractDTO.getExposureAmount());

                businessContractService.createBusinessContract(businessContract);
            }

            result.put("success", true);
            result.put("message", "导入成功");
            result.put("createdCompanies", company.getCompanyId() == null ? 1 : 0); // 如果是新创建的
            result.put("createdCategories", createdCategories);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "导入失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }


}