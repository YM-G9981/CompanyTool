package com.example.controller.impl;

import com.example.entity.BusinessContract;
import com.example.service.BusinessContractService;
import com.example.service.BusinessContractService.CategoryBusinessStats;
import com.example.service.BusinessContractService.CompanyCreditUsage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/business-contracts")
@Validated
public class BusinessContractController {

    @Autowired
    private BusinessContractService businessContractService;

    // 获取所有业务合同
    @GetMapping
    public ResponseEntity<List<BusinessContract>> getAllBusinessContracts() {
        try {
            List<BusinessContract> contracts = businessContractService.getAllBusinessContracts();

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据ID获取业务合同
    @GetMapping("/{id}")
    public ResponseEntity<BusinessContract> getBusinessContractById(@PathVariable("id") Integer id) {
        Optional<BusinessContract> contractData = businessContractService.getBusinessContractById(id);

        if (contractData.isPresent()) {
            return new ResponseEntity<>(contractData.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 根据合同号获取业务合同
    @GetMapping("/by-contract-number/{contractNumber}")
    public ResponseEntity<BusinessContract> getBusinessContractByContractNumber(@PathVariable("contractNumber") String contractNumber) {
        try {
            BusinessContract contract = businessContractService.getBusinessContractByContractNumber(contractNumber);

            if (contract != null) {
                return new ResponseEntity<>(contract, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 创建业务合同（会自动更新额度合同余额）
    @PostMapping
    public ResponseEntity<?> createBusinessContract(@Valid @RequestBody BusinessContract businessContract) {
        try {
            BusinessContract newContract = businessContractService.createBusinessContract(businessContract);
            return new ResponseEntity<>(newContract, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 更新业务合同（会自动更新额度合同余额）
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBusinessContract(
            @PathVariable("id") Integer id,
            @Valid @RequestBody BusinessContract businessContract) {

        try {
            BusinessContract updatedContract = businessContractService.updateBusinessContract(id, businessContract);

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

    // 删除业务合同（会自动恢复额度合同余额）
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteBusinessContract(@PathVariable("id") Integer id) {
        try {
            boolean deleted = businessContractService.deleteBusinessContract(id);

            if (deleted) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据额度合同ID获取业务合同
    @GetMapping("/by-credit-contract/{creditContractId}")
    public ResponseEntity<List<BusinessContract>> getBusinessContractsByCreditContractId(@PathVariable("creditContractId") Integer creditContractId) {
        try {
            List<BusinessContract> contracts = businessContractService.getBusinessContractsByCreditContractId(creditContractId);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 获取即将到期的业务合同
    @GetMapping("/expiring")
    public ResponseEntity<List<BusinessContract>> getExpiringBusinessContracts(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        try {
            List<BusinessContract> contracts = businessContractService.getExpiringBusinessContracts(from, to);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据业务金额范围查找
    @GetMapping("/by-business-amount-range")
    public ResponseEntity<List<BusinessContract>> getBusinessContractsByBusinessAmountRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        try {
            List<BusinessContract> contracts = businessContractService.getBusinessContractsByBusinessAmountRange(min, max);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    // 根据公司ID获取业务合同
    @GetMapping("/by-company/{companyId}")
    public ResponseEntity<List<BusinessContract>> getBusinessContractsByCompanyId(@PathVariable("companyId") Integer companyId) {
        try {
            List<BusinessContract> contracts = businessContractService.getBusinessContractsByCompanyId(companyId);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据公司ID获取即将到期的业务合同
    @GetMapping("/by-company/{companyId}/expiring")
    public ResponseEntity<List<BusinessContract>> getExpiringBusinessContractsByCompanyId(
            @PathVariable("companyId") Integer companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        try {
            List<BusinessContract> contracts = businessContractService.getExpiringBusinessContractsByCompanyId(companyId, from, to);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 获取公司的额度使用情况
    @GetMapping("/company-credit-usage/{companyId}")
    public ResponseEntity<CompanyCreditUsage> getCompanyCreditUsage(@PathVariable("companyId") Integer companyId) {
        try {
            CompanyCreditUsage usage = businessContractService.getCompanyCreditUsage(companyId);
            return new ResponseEntity<>(usage, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据分类ID获取业务合同
    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<BusinessContract>> getBusinessContractsByCategoryId(@PathVariable("categoryId") Integer categoryId) {
        try {
            List<BusinessContract> contracts = businessContractService.getBusinessContractsByCategoryId(categoryId);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据公司ID和分类ID获取业务合同
    @GetMapping("/by-company/{companyId}/category/{categoryId}")
    public ResponseEntity<List<BusinessContract>> getBusinessContractsByCompanyIdAndCategoryId(
            @PathVariable("companyId") Integer companyId,
            @PathVariable("categoryId") Integer categoryId) {
        try {
            List<BusinessContract> contracts = businessContractService.getBusinessContractsByCompanyIdAndCategoryId(companyId, categoryId);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 获取分类的业务统计信息
    @GetMapping("/category-stats/{categoryId}")
    public ResponseEntity<CategoryBusinessStats> getCategoryBusinessStats(@PathVariable("categoryId") Integer categoryId) {
        try {
            CategoryBusinessStats stats = businessContractService.getCategoryBusinessStats(categoryId);
            return new ResponseEntity<>(stats, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据起始日期范围查询业务合同
    @GetMapping("/by-start-date-range")
    public ResponseEntity<List<BusinessContract>> getBusinessContractsByStartDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateTo) {
        try {
            List<BusinessContract> contracts = businessContractService.getBusinessContractsByStartDateRange(startDateFrom, startDateTo);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 根据结束日期范围查询业务合同
    @GetMapping("/by-end-date-range")
    public ResponseEntity<List<BusinessContract>> getBusinessContractsByEndDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDateTo) {
        try {
            List<BusinessContract> contracts = businessContractService.getBusinessContractsByEndDateRange(endDateFrom, endDateTo);

            if (contracts.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            return new ResponseEntity<>(contracts, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}