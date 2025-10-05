package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
public class BusinessContractImportDTO {
    private String categoryName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal businessAmount;
    private BigDecimal exposureAmount;
    private String contractNumber;

}
