package com.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "credit_contracts")
@Data
public class CreditContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "contract_id")
    private Integer contractId;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    @NotNull(message = "公司不能为空")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    @Column(name = "contract_number", nullable = false, unique = true, length = 50)
    @NotBlank(message = "额度合同号不能为空")
    @Size(max = 50, message = "额度合同号长度不能超过50个字符")
    private String contractNumber;

    @Column(name = "start_date", nullable = false)
    @NotNull(message = "起始日期不能为空")
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    @Column(name = "credit_amount", nullable = false, precision = 15, scale = 2)
    @NotNull(message = "额度金额不能为空")
    @DecimalMin(value = "0.0", inclusive = false, message = "额度金额必须大于0")
    private BigDecimal creditAmount;

    @Column(name = "exposure_amount", nullable = false, precision = 15, scale = 2)
    @NotNull(message = "敞口金额不能为空")
    @DecimalMin(value = "0.0", message = "敞口金额不能小于0")
    private BigDecimal exposureAmount;

    @Column(name = "credit_balance", nullable = false, precision = 15, scale = 2)
    @NotNull(message = "额度余额不能为空")
    @DecimalMin(value = "0.0", message = "额度余额不能小于0")
    private BigDecimal creditBalance;

    @Column(name = "exposure_balance", nullable = false, precision = 15, scale = 2)
    @NotNull(message = "敞口余额不能为空")
    @DecimalMin(value = "0.0", message = "敞口余额不能小于0")
    private BigDecimal exposureBalance;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    // 业务逻辑验证
    @AssertTrue(message = "结束日期必须在起始日期之后")
    public boolean isEndDateAfterStartDate() {
        return endDate == null || startDate == null || endDate.isAfter(startDate);
    }

    @AssertTrue(message = "敞口金额不能超过额度金额")
    public boolean isExposureAmountValid() {
        return exposureAmount == null || creditAmount == null ||
                exposureAmount.compareTo(creditAmount) <= 0;
    }

    @AssertTrue(message = "敞口余额不能超过额度余额")
    public boolean isExposureBalanceValid() {
        return exposureBalance == null || creditBalance == null ||
                exposureBalance.compareTo(creditBalance) <= 0;
    }

    // 无参构造器
    public CreditContract() {
    }

    // 带参构造器
    public CreditContract(Company company, String contractNumber, LocalDate startDate,
                          LocalDate endDate, BigDecimal creditAmount, BigDecimal exposureAmount,
                          BigDecimal creditBalance, BigDecimal exposureBalance, LocalDate nextReviewDate) {
        this.company = company;
        this.contractNumber = contractNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.creditAmount = creditAmount;
        this.exposureAmount = exposureAmount;
        this.creditBalance = creditBalance;
        this.exposureBalance = exposureBalance;
        this.nextReviewDate = nextReviewDate;
    }
}