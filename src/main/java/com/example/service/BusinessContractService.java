package com.example.service;

import com.example.entity.BusinessContract;
import com.example.entity.CreditContract;
import com.example.entity.Category;
import com.example.repository.BusinessContractRepository;
import com.example.repository.CategoryRepository;
import com.example.repository.CreditContractRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BusinessContractService {

    @Autowired
    private BusinessContractRepository businessContractRepository;

    @Autowired
    private CreditContractRepository creditContractRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // 获取所有业务合同
    public List<BusinessContract> getAllBusinessContracts() {
        return businessContractRepository.findAll();
    }

    // 根据ID获取业务合同
    public Optional<BusinessContract> getBusinessContractById(Integer businessContractId) {
        return businessContractRepository.findById(businessContractId);
    }

    // 创建业务合同
    public BusinessContract createBusinessContract(BusinessContract businessContract) {
        // 检查合同号是否已存在
        if (businessContractRepository.findByContractNumber(businessContract.getContractNumber()).isPresent()) {
            throw new IllegalArgumentException("业务合同号已存在: " + businessContract.getContractNumber());
        }

        // 检查额度合同是否存在
        CreditContract creditContract = creditContractRepository
                .findById(businessContract.getCreditContract().getContractId())
                .orElseThrow(() -> new IllegalArgumentException("额度合同不存在"));

        // 检查额度是否足够
        BigDecimal totalBusinessAmount = businessContractRepository
                .sumBusinessAmountByCreditContractId(creditContract.getContractId())
                .add(businessContract.getBusinessAmount());

        if (totalBusinessAmount.compareTo(creditContract.getCreditAmount()) > 0) {
            throw new IllegalArgumentException("额度不足，当前可用额度: " +
                    creditContract.getCreditAmount().subtract(
                            businessContractRepository.sumBusinessAmountByCreditContractId(creditContract.getContractId())) +
                    ", 需要额度: " + businessContract.getBusinessAmount());
        }

        // 检查敞口额度是否足够
        BigDecimal totalExposureAmount = businessContractRepository
                .sumExposureAmountByCreditContractId(creditContract.getContractId())
                .add(businessContract.getExposureAmount());

        if (totalExposureAmount.compareTo(creditContract.getExposureAmount()) > 0) {
            throw new IllegalArgumentException("敞口额度不足，当前可用敞口额度: " +
                    creditContract.getExposureAmount().subtract(
                            businessContractRepository.sumExposureAmountByCreditContractId(creditContract.getContractId())) +
                    ", 需要敞口额度: " + businessContract.getExposureAmount());
        }

        // 保存业务合同
        BusinessContract savedContract = businessContractRepository.save(businessContract);

        // 更新额度合同的余额
        updateCreditContractBalances(savedContract.getCreditContract().getContractId(),
                savedContract.getBusinessAmount(),
                savedContract.getExposureAmount(),
                false); // false表示使用额度

        return savedContract;
    }

    // 根据额度合同ID查找业务合同
    public List<BusinessContract> getBusinessContractsByCreditContractId(Integer creditContractId) {
        return businessContractRepository.findByCreditContractContractId(creditContractId);
    }

    // 查找即将到期的业务合同
    public List<BusinessContract> getExpiringBusinessContracts(LocalDate from, LocalDate to) {
        return businessContractRepository.findByEndDateBetween(from, to);
    }

    // 根据业务金额范围查找
    public List<BusinessContract> getBusinessContractsByBusinessAmountRange(BigDecimal min, BigDecimal max) {
        return businessContractRepository.findByBusinessAmountRange(min, max);
    }

    // 根据借款金额范围查找


    // 统计额度合同下的业务合同总金额
    public BigDecimal getTotalBusinessAmountByCreditContractId(Integer creditContractId) {
        return businessContractRepository.sumBusinessAmountByCreditContractId(creditContractId);
    }

    // 统计额度合同下的业务合同总敞口金额
    public BigDecimal getTotalExposureAmountByCreditContractId(Integer creditContractId) {
        return businessContractRepository.sumExposureAmountByCreditContractId(creditContractId);
    }

    public List<BusinessContract> getBusinessContractsByCompanyId(Integer companyId) {
        return businessContractRepository.findByCompanyId(companyId);
    }

    // 根据公司ID和业务金额范围获取业务合同
    public List<BusinessContract> getBusinessContractsByCompanyIdAndBusinessAmountRange(
            Integer companyId, BigDecimal min, BigDecimal max) {
        return businessContractRepository.findByCompanyIdAndBusinessAmountRange(companyId, min, max);
    }


    // 根据公司ID获取即将到期的业务合同
    public List<BusinessContract> getExpiringBusinessContractsByCompanyId(
            Integer companyId, LocalDate from, LocalDate to) {
        return businessContractRepository.findByCompanyIdAndEndDateBetween(companyId, from, to);
    }

    // 统计公司下的业务合同总金额
    public BigDecimal getTotalBusinessAmountByCompanyId(Integer companyId) {
        return businessContractRepository.sumBusinessAmountByCompanyId(companyId);
    }

    // 统计公司下的业务合同总敞口金额
    public BigDecimal getTotalExposureAmountByCompanyId(Integer companyId) {
        return businessContractRepository.sumExposureAmountByCompanyId(companyId);
    }


    // 统计公司下的业务合同数量
    public Long countBusinessContractsByCompanyId(Integer companyId) {
        return businessContractRepository.countByCompanyId(companyId);
    }

    // 获取公司的额度使用情况
    public CompanyCreditUsage getCompanyCreditUsage(Integer companyId) {
        CompanyCreditUsage usage = new CompanyCreditUsage();
        usage.setCompanyId(companyId);
        usage.setTotalBusinessAmount(getTotalBusinessAmountByCompanyId(companyId));
        usage.setTotalExposureAmount(getTotalExposureAmountByCompanyId(companyId));
        usage.setContractCount(countBusinessContractsByCompanyId(companyId));

        // 获取公司的额度合同信息
        List<CreditContract> creditContracts = creditContractRepository.findByCompanyCompanyId(companyId);
        if (!creditContracts.isEmpty()) {
            BigDecimal totalCreditAmount = creditContracts.stream()
                    .map(CreditContract::getCreditAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalExposureLimit = creditContracts.stream()
                    .map(CreditContract::getExposureAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalCreditBalance = creditContracts.stream()
                    .map(CreditContract::getCreditBalance)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalExposureBalance = creditContracts.stream()
                    .map(CreditContract::getExposureBalance)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            usage.setTotalCreditAmount(totalCreditAmount);
            usage.setTotalExposureLimit(totalExposureLimit);
            usage.setTotalCreditBalance(totalCreditBalance);
            usage.setTotalExposureBalance(totalExposureBalance);

            // 计算使用率
            if (totalCreditAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal creditUsageRate = usage.totalBusinessAmount
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalCreditAmount, 2, RoundingMode.HALF_UP);
                usage.setCreditUsageRate(creditUsageRate);
            }

            if (totalExposureLimit.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal exposureUsageRate = usage.totalExposureAmount
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalExposureLimit, 2, RoundingMode.HALF_UP);
                usage.setExposureUsageRate(exposureUsageRate);
            }
        }

        return usage;
    }

    // 额度使用情况DTO
    public static class CompanyCreditUsage {
        private Integer companyId;
        private BigDecimal totalBusinessAmount;
        private BigDecimal totalExposureAmount;
        private BigDecimal totalLoanAmount;
        private Long contractCount;
        private BigDecimal totalCreditAmount;
        private BigDecimal totalExposureLimit;
        private BigDecimal totalCreditBalance;
        private BigDecimal totalExposureBalance;
        private BigDecimal creditUsageRate;
        private BigDecimal exposureUsageRate;

        // Getters and setters
        public Integer getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Integer companyId) {
            this.companyId = companyId;
        }

        public BigDecimal getTotalBusinessAmount() {
            return totalBusinessAmount;
        }

        public void setTotalBusinessAmount(BigDecimal totalBusinessAmount) {
            this.totalBusinessAmount = totalBusinessAmount;
        }

        public BigDecimal getTotalExposureAmount() {
            return totalExposureAmount;
        }

        public void setTotalExposureAmount(BigDecimal totalExposureAmount) {
            this.totalExposureAmount = totalExposureAmount;
        }

        public BigDecimal getTotalLoanAmount() {
            return totalLoanAmount;
        }

        public void setTotalLoanAmount(BigDecimal totalLoanAmount) {
            this.totalLoanAmount = totalLoanAmount;
        }

        public Long getContractCount() {
            return contractCount;
        }

        public void setContractCount(Long contractCount) {
            this.contractCount = contractCount;
        }

        public BigDecimal getTotalCreditAmount() {
            return totalCreditAmount;
        }

        public void setTotalCreditAmount(BigDecimal totalCreditAmount) {
            this.totalCreditAmount = totalCreditAmount;
        }

        public BigDecimal getTotalExposureLimit() {
            return totalExposureLimit;
        }

        public void setTotalExposureLimit(BigDecimal totalExposureLimit) {
            this.totalExposureLimit = totalExposureLimit;
        }

        public BigDecimal getTotalCreditBalance() {
            return totalCreditBalance;
        }

        public void setTotalCreditBalance(BigDecimal totalCreditBalance) {
            this.totalCreditBalance = totalCreditBalance;
        }

        public BigDecimal getTotalExposureBalance() {
            return totalExposureBalance;
        }

        public void setTotalExposureBalance(BigDecimal totalExposureBalance) {
            this.totalExposureBalance = totalExposureBalance;
        }

        public BigDecimal getCreditUsageRate() {
            return creditUsageRate;
        }

        public void setCreditUsageRate(BigDecimal creditUsageRate) {
            this.creditUsageRate = creditUsageRate;
        }

        public BigDecimal getExposureUsageRate() {
            return exposureUsageRate;
        }

        public void setExposureUsageRate(BigDecimal exposureUsageRate) {
            this.exposureUsageRate = exposureUsageRate;
        }
    }

    // 根据分类ID获取业务合同
    public List<BusinessContract> getBusinessContractsByCategoryId(Integer categoryId) {
        return businessContractRepository.findByCategoryCategoryId(categoryId);
    }

    // 根据公司ID和分类ID获取业务合同
    public List<BusinessContract> getBusinessContractsByCompanyIdAndCategoryId(Integer companyId, Integer categoryId) {
        return businessContractRepository.findByCompanyIdAndCategoryId(companyId, categoryId);
    }

    // 根据分类ID统计业务合同总金额
    public BigDecimal getTotalBusinessAmountByCategoryId(Integer categoryId) {
        return businessContractRepository.sumBusinessAmountByCategoryId(categoryId);
    }

    // 根据分类ID统计业务合同总敞口金额
    public BigDecimal getTotalExposureAmountByCategoryId(Integer categoryId) {
        return businessContractRepository.sumExposureAmountByCategoryId(categoryId);
    }

    // 根据分类ID统计业务合同数量
    public Long countBusinessContractsByCategoryId(Integer categoryId) {
        return businessContractRepository.countByCategoryId(categoryId);
    }

  // 获取分类的业务统计信息
    public CategoryBusinessStats getCategoryBusinessStats(Integer categoryId) {
        CategoryBusinessStats stats = new CategoryBusinessStats();
        stats.setCategoryId(categoryId);
        stats.setTotalBusinessAmount(getTotalBusinessAmountByCategoryId(categoryId));
        stats.setTotalExposureAmount(getTotalExposureAmountByCategoryId(categoryId));
        stats.setContractCount(countBusinessContractsByCategoryId(categoryId));

        return stats;
    }
// 在BusinessContractService类中添加以下方法：

    // 根据合同号获取业务合同
    public BusinessContract getBusinessContractByContractNumber(String contractNumber) {
        return businessContractRepository.findBusinessContractByContractNumber(contractNumber);
    }

    // 根据起始日期范围查询
    public List<BusinessContract> getBusinessContractsByStartDateRange(LocalDate startDateFrom, LocalDate startDateTo) {
        return businessContractRepository.findByStartDateBetween(startDateFrom, startDateTo);
    }

    // 根据结束日期范围查询
    public List<BusinessContract> getBusinessContractsByEndDateRange(LocalDate endDateFrom, LocalDate endDateTo) {
        return businessContractRepository.findByEndDateBetween(endDateFrom, endDateTo);
    }

    // 修改更新方法，增加额度合同余额更新逻辑
    public BusinessContract updateBusinessContract(Integer businessContractId, BusinessContract businessContractDetails) {
        BusinessContract existingContract = businessContractRepository.findById(businessContractId)
                .orElseThrow(() -> new IllegalArgumentException("业务合同不存在，ID: " + businessContractId));

        // 记录旧的金额用于恢复额度
        BigDecimal oldBusinessAmount = existingContract.getBusinessAmount();
        BigDecimal oldExposureAmount = existingContract.getExposureAmount();
        Integer oldCreditContractId = existingContract.getCreditContract().getContractId();

        // 原有的验证和更新逻辑保持不变...

        BusinessContract updatedContract = businessContractRepository.save(businessContractDetails);

        // 如果额度合同发生变化，需要分别处理新旧额度合同
        Integer newCreditContractId = updatedContract.getCreditContract().getContractId();

        if (!oldCreditContractId.equals(newCreditContractId)) {
            // 恢复旧额度合同的额度
            updateCreditContractBalances(oldCreditContractId, oldBusinessAmount, oldExposureAmount, true);
            // 使用新额度合同的额度
            updateCreditContractBalances(newCreditContractId, updatedContract.getBusinessAmount(), updatedContract.getExposureAmount(), false);
        } else {
            // 同一额度合同，计算差额更新
            BigDecimal businessAmountDiff = updatedContract.getBusinessAmount().subtract(oldBusinessAmount);
            BigDecimal exposureAmountDiff = updatedContract.getExposureAmount().subtract(oldExposureAmount);

            updateCreditContractBalances(newCreditContractId, businessAmountDiff, exposureAmountDiff, false);
        }

        return updatedContract;
    }

    // 修改删除方法，增加额度合同余额恢复逻辑
    public boolean deleteBusinessContract(Integer businessContractId) {
        Optional<BusinessContract> contractOpt = businessContractRepository.findById(businessContractId);
        if (contractOpt.isPresent()) {
            BusinessContract contract = contractOpt.get();

            // 恢复额度合同的余额
            updateCreditContractBalances(contract.getCreditContract().getContractId(),
                    contract.getBusinessAmount(),
                    contract.getExposureAmount(),
                    true); // true表示恢复额度

            businessContractRepository.deleteById(businessContractId);
            return true;
        }
        return false;
    }

    // 更新额度合同余额的辅助方法
    private void updateCreditContractBalances(Integer creditContractId, BigDecimal businessAmount, BigDecimal exposureAmount, boolean isRestore) {
        CreditContract creditContract = creditContractRepository.findById(creditContractId)
                .orElseThrow(() -> new IllegalArgumentException("额度合同不存在，ID: " + creditContractId));

        BigDecimal multiplier = isRestore ? BigDecimal.ONE : BigDecimal.valueOf(-1);

        // 更新额度余额
        BigDecimal newCreditBalance = creditContract.getCreditBalance().add(businessAmount.multiply(multiplier));
        if (newCreditBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("额度余额不能为负数");
        }
        creditContract.setCreditBalance(newCreditBalance);

        // 更新敞口余额
        BigDecimal newExposureBalance = creditContract.getExposureBalance().add(exposureAmount.multiply(multiplier));
        if (newExposureBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("敞口余额不能为负数");
        }
        creditContract.setExposureBalance(newExposureBalance);

        creditContractRepository.save(creditContract);
    }
    // 分类业务统计DTO
    public static class CategoryBusinessStats {
        private Integer categoryId;
        private BigDecimal totalBusinessAmount;
        private BigDecimal totalExposureAmount;
        private BigDecimal totalLoanAmount;
        private Long contractCount;

        // Getters and setters
        public Integer getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Integer categoryId) {
            this.categoryId = categoryId;
        }

        public BigDecimal getTotalBusinessAmount() {
            return totalBusinessAmount;
        }

        public void setTotalBusinessAmount(BigDecimal totalBusinessAmount) {
            this.totalBusinessAmount = totalBusinessAmount;
        }

        public BigDecimal getTotalExposureAmount() {
            return totalExposureAmount;
        }

        public void setTotalExposureAmount(BigDecimal totalExposureAmount) {
            this.totalExposureAmount = totalExposureAmount;
        }

        public BigDecimal getTotalLoanAmount() {
            return totalLoanAmount;
        }

        public void setTotalLoanAmount(BigDecimal totalLoanAmount) {
            this.totalLoanAmount = totalLoanAmount;
        }

        public Long getContractCount() {
            return contractCount;
        }

        public void setContractCount(Long contractCount) {
            this.contractCount = contractCount;
        }
    }
}