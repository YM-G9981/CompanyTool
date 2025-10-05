package com.example.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class CreditContractExportDTO {
    // 额度合同基本信息
    private Integer contractId;
    private String contractNumber;
    private String companyName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal creditAmount;
    private BigDecimal exposureAmount;
    private BigDecimal creditBalance;
    private BigDecimal exposureBalance;
    private LocalDate nextReviewDate;

    // 业务合同列表
    private List<BusinessContractExportDTO> businessContracts = new ArrayList<>();

    @Data
    public static class BusinessContractExportDTO {
        private String contractNumber;
        private String categoryName;
        private LocalDate startDate;
        private LocalDate endDate;
        private BigDecimal businessAmount;
        private BigDecimal exposureAmount;
    }
}