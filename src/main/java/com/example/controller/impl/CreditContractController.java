package com.example.controller.impl;

import com.example.entity.CreditContract;
import com.example.service.CreditContractService;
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
@RequestMapping("/api/credit-contracts")
@Validated
public class CreditContractController {

    @Autowired
    private CreditContractService creditContractService;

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
}