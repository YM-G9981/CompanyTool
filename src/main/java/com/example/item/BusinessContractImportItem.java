package com.example.item;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
public class BusinessContractImportItem {
    private String contractNumber;
    private String categoryName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal businessAmount;
    private BigDecimal exposureAmount;

    // getters and setters
}