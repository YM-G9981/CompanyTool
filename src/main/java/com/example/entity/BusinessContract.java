package com.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "business_contracts")
@Data
public class BusinessContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "business_contract_id")
    private Integer businessContractId;

    @ManyToOne
    @JoinColumn(name = "credit_contract_id", nullable = false)
    @NotNull(message = "额度合同不能为空")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private CreditContract creditContract;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    @NotNull(message = "业务分类不能为空")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Category category;

    @Column(name = "contract_number", nullable = false, unique = true, length = 50)
    @NotBlank(message = "业务合同号不能为空")
    @Size(max = 50, message = "业务合同号长度不能超过50个字符")
    private String contractNumber;

    @Column(name = "start_date", nullable = false)
    @NotNull(message = "起始日期不能为空")
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    @Column(name = "business_amount", nullable = false, precision = 15, scale = 2)
    @NotNull(message = "业务金额不能为空")
    @DecimalMin(value = "0.0", inclusive = false, message = "业务金额必须大于0")
    private BigDecimal businessAmount;

    @Column(name = "exposure_amount", nullable = false, precision = 15, scale = 2)
    @NotNull(message = "敞口金额不能为空")
    @DecimalMin(value = "0.0", message = "敞口金额不能小于0")
    private BigDecimal exposureAmount;

    // 业务逻辑验证
    @AssertTrue(message = "结束日期必须在起始日期之后")
    public boolean isEndDateAfterStartDate() {
        return endDate == null || startDate == null || endDate.isAfter(startDate);
    }

    @AssertTrue(message = "敞口金额不能超过业务金额")
    public boolean isExposureAmountValid() {
        return exposureAmount == null || businessAmount == null ||
                exposureAmount.compareTo(businessAmount) <= 0;
    }



    // 无参构造器
    public BusinessContract() {
    }

    // 带参构造器
    public BusinessContract(CreditContract creditContract, Category category, String contractNumber,
                            LocalDate startDate, LocalDate endDate,
                            BigDecimal businessAmount, BigDecimal exposureAmount,
                            BigDecimal loanAmount) {
        this.creditContract = creditContract;
        this.category = category;
        this.contractNumber = contractNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.businessAmount = businessAmount;
        this.exposureAmount = exposureAmount;
    }
}