package com.example.item;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreditContractImportItem {
    private String contractNumber;
    private String companyName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal creditAmount;
    private BigDecimal exposureAmount;
    private BigDecimal creditBalance;
    private BigDecimal exposureBalance;
    private LocalDate nextReviewDate;

    // getters and setters
}
