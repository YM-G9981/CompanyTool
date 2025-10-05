package com.example.dto;

import com.example.item.BusinessContractImportItem;
import com.example.item.CreditContractImportItem;
import lombok.Data;

import java.util.List;

@Data
public class CreditContractImportDTO {
    private CreditContractImportItem creditContract;
    private List<BusinessContractImportDTO> businessContracts;

    // getters and setters
}