package com.example.service;

import com.example.entity.CreditContract;
import com.example.repository.BusinessContractRepository;
import com.example.repository.CreditContractRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CreditContractService {

    @Autowired
    private BusinessContractRepository businessContractRepository;
    @Autowired
    private CreditContractRepository creditContractRepository;

    // 获取所有额度合同
    public List<CreditContract> getAllCreditContracts() {
        return creditContractRepository.findAll();
    }

    // 根据ID获取额度合同
    public Optional<CreditContract> getCreditContractById(Integer contractId) {
        return creditContractRepository.findById(contractId);
    }

    // 创建额度合同
    public CreditContract createCreditContract(CreditContract creditContract) {
        // 检查合同号是否已存在
        if (creditContractRepository.findByContractNumber(creditContract.getContractNumber()).isPresent()) {
            throw new IllegalArgumentException("合同号已存在: " + creditContract.getContractNumber());
        }

        return creditContractRepository.save(creditContract);
    }

    // 更新额度合同
    public CreditContract updateCreditContract(Integer contractId, CreditContract creditContractDetails) {
        CreditContract creditContract = creditContractRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("额度合同不存在，ID: " + contractId));

        // 检查合同号是否已被其他合同使用
        if (creditContractRepository.existsByContractNumberAndNotId(
                creditContractDetails.getContractNumber(), contractId)) {
            throw new IllegalArgumentException("合同号已被其他合同使用: " + creditContractDetails.getContractNumber());
        }

        // 更新字段
        creditContract.setCompany(creditContractDetails.getCompany());
        creditContract.setContractNumber(creditContractDetails.getContractNumber());
        creditContract.setStartDate(creditContractDetails.getStartDate());
        creditContract.setEndDate(creditContractDetails.getEndDate());
        creditContract.setCreditAmount(creditContractDetails.getCreditAmount());
        creditContract.setExposureAmount(creditContractDetails.getExposureAmount());
        creditContract.setCreditBalance(creditContractDetails.getCreditBalance());
        creditContract.setExposureBalance(creditContractDetails.getExposureBalance());
        creditContract.setNextReviewDate(creditContractDetails.getNextReviewDate());

        return creditContractRepository.save(creditContract);
    }

    // 删除额度合同
    public boolean deleteCreditContract(Integer contractId) {
        if (creditContractRepository.existsById(contractId)) {
            businessContractRepository.deleteByCreditContractContractId(contractId);
            creditContractRepository.deleteById(contractId);
            return true;
        }
        return false;
    }

    // 根据公司ID查找额度合同
    public List<CreditContract> getCreditContractsByCompanyId(Integer companyId) {
        return creditContractRepository.findByCompanyCompanyId(companyId);
    }

    // 查找即将到期的合同
    public List<CreditContract> getExpiringContracts(LocalDate from, LocalDate to) {
        return creditContractRepository.findByEndDateBetween(from, to);
    }

    // 查找需要年审的合同
    public List<CreditContract> getContractsDueForReview(LocalDate from, LocalDate to) {
        return creditContractRepository.findByNextReviewDateBetween(from, to);
    }

    // 根据额度余额范围查找
    public List<CreditContract> getContractsByCreditBalanceRange(BigDecimal min, BigDecimal max) {
        return creditContractRepository.findByCreditBalanceRange(min, max);
    }

    // 使用额度（减少额度余额和敞口余额）
    public CreditContract useCredit(Integer contractId, BigDecimal amount, boolean isExposure) {
        CreditContract contract = creditContractRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("额度合同不存在，ID: " + contractId));

        if (contract.getCreditBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("额度余额不足");
        }

        // 更新额度余额
        contract.setCreditBalance(contract.getCreditBalance().subtract(amount));

        // 如果是敞口业务，更新敞口余额
        if (isExposure) {
            if (contract.getExposureBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException("敞口余额不足");
            }
            contract.setExposureBalance(contract.getExposureBalance().subtract(amount));
        }

        return creditContractRepository.save(contract);
    }

    // 恢复额度（增加额度余额和敞口余额）
    public CreditContract restoreCredit(Integer contractId, BigDecimal amount, boolean isExposure) {
        CreditContract contract = creditContractRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("额度合同不存在，ID: " + contractId));

        // 更新额度余额（不能超过总额度）
        BigDecimal newCreditBalance = contract.getCreditBalance().add(amount);
        if (newCreditBalance.compareTo(contract.getCreditAmount()) > 0) {
            newCreditBalance = contract.getCreditAmount();
        }
        contract.setCreditBalance(newCreditBalance);

        // 如果是敞口业务，更新敞口余额（不能超过总敞口）
        if (isExposure) {
            BigDecimal newExposureBalance = contract.getExposureBalance().add(amount);
            if (newExposureBalance.compareTo(contract.getExposureAmount()) > 0) {
                newExposureBalance = contract.getExposureAmount();
            }
            contract.setExposureBalance(newExposureBalance);
        }

        return creditContractRepository.save(contract);
    }
}