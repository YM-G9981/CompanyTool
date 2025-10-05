package com.example.service;

import com.example.dto.CreditContractExportDTO;
import com.example.entity.CreditContract;
import com.example.entity.BusinessContract;
import com.example.repository.CreditContractRepository;
import com.example.repository.BusinessContractRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class CreditContractExportService {

    @Autowired
    private CreditContractRepository creditContractRepository;

    @Autowired
    private BusinessContractRepository businessContractRepository;

    @Autowired
    private BusinessContractService businessContractService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 导出单个额度合同到Excel
     */
    public byte[] exportSingleCreditContractToExcel(Integer contractId) throws IOException {
        CreditContractExportDTO exportData = getCreditContractExportData(contractId);
        return generateExcel(exportData, exportData.getCompanyName() + "_" + exportData.getContractNumber());
    }

    /**
     * 导出所有额度合同到Excel
     */
    public byte[] exportAllCreditContractsToExcel() throws IOException {
        List<CreditContract> creditContracts = creditContractRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // 创建汇总sheet
            createSummarySheet(workbook, creditContracts);

            // 为每个额度合同创建单独的sheet
            for (CreditContract creditContract : creditContracts) {
                CreditContractExportDTO exportData = getCreditContractExportData(creditContract.getContractId());
                createCreditContractSheet(workbook, exportData);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 获取额度合同导出数据
     */
    private CreditContractExportDTO getCreditContractExportData(Integer contractId) {
        CreditContract creditContract = creditContractRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("额度合同不存在，ID: " + contractId));

        CreditContractExportDTO exportDTO = getCreditContractExportDTO(creditContract);

        // 获取业务合同数据
        List<BusinessContract> businessContracts = businessContractRepository
                .findByCreditContractContractId(contractId);

        for (BusinessContract businessContract : businessContracts) {
            CreditContractExportDTO.BusinessContractExportDTO businessDTO =
                    new CreditContractExportDTO.BusinessContractExportDTO();
            businessDTO.setContractNumber(businessContract.getContractNumber());
            businessDTO.setCategoryName(businessContract.getCategory().getName());
            businessDTO.setStartDate(businessContract.getStartDate());
            businessDTO.setEndDate(businessContract.getEndDate());
            businessDTO.setBusinessAmount(businessContract.getBusinessAmount());
            businessDTO.setExposureAmount(businessContract.getExposureAmount());

            exportDTO.getBusinessContracts().add(businessDTO);
        }

        return exportDTO;
    }

    private static CreditContractExportDTO getCreditContractExportDTO(CreditContract creditContract) {
        CreditContractExportDTO exportDTO = new CreditContractExportDTO();
        exportDTO.setContractId(creditContract.getContractId());
        exportDTO.setContractNumber(creditContract.getContractNumber());
        exportDTO.setCompanyName(creditContract.getCompany().getName());
        exportDTO.setStartDate(creditContract.getStartDate());
        exportDTO.setEndDate(creditContract.getEndDate());
        exportDTO.setCreditAmount(creditContract.getCreditAmount());
        exportDTO.setExposureAmount(creditContract.getExposureAmount());
        exportDTO.setCreditBalance(creditContract.getCreditBalance());
        exportDTO.setExposureBalance(creditContract.getExposureBalance());
        exportDTO.setNextReviewDate(creditContract.getNextReviewDate());
        return exportDTO;
    }

    /**
     * 生成单个额度合同的Excel
     */
    private byte[] generateExcel(CreditContractExportDTO exportData, String sheetName) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            createCreditContractSheet(workbook, exportData);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 创建额度合同详情sheet
     */
    private void createCreditContractSheet(Workbook workbook, CreditContractExportDTO exportData) {
        String safeSheetName = getSafeSheetName(exportData.getCompanyName() + "_" + exportData.getContractNumber());
        Sheet sheet = workbook.createSheet(safeSheetName);

        // 创建样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle boldStyle = createBoldStyle(workbook);
        CellStyle moneyStyle = createMoneyStyle(workbook);

        int rowNum = 0;

        // 额度合同基本信息
        rowNum = createCreditContractBasicInfo(sheet, exportData, headerStyle, boldStyle, moneyStyle, rowNum);

        // 空一行
        rowNum++;

        // 业务合同列表
        rowNum = createBusinessContractsTable(sheet, exportData, headerStyle, moneyStyle, rowNum);

        // 自动调整列宽
        autoSizeColumns(sheet, 7);
    }

    /**
     * 创建汇总sheet
     */
    private void createSummarySheet(Workbook workbook, List<CreditContract> creditContracts) {
        Sheet sheet = workbook.createSheet("额度合同汇总");

        // 创建样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle moneyStyle = createMoneyStyle(workbook);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"合同ID", "合同号", "公司名称", "起始日期", "结束日期",
                "额度金额", "敞口金额", "额度余额", "敞口余额", "下次年审日期", "业务合同数量"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        int rowNum = 1;
        BigDecimal totalCreditAmount = BigDecimal.ZERO;
        BigDecimal totalExposureAmount = BigDecimal.ZERO;
        BigDecimal totalCreditBalance = BigDecimal.ZERO;
        BigDecimal totalExposureBalance = BigDecimal.ZERO;

        for (CreditContract contract : creditContracts) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(contract.getContractId());
            row.createCell(1).setCellValue(contract.getContractNumber());
            row.createCell(2).setCellValue(contract.getCompany().getName());
            row.createCell(3).setCellValue(contract.getStartDate().format(DATE_FORMATTER));
            row.createCell(4).setCellValue(contract.getEndDate().format(DATE_FORMATTER));

            Cell creditAmountCell = row.createCell(5);
            creditAmountCell.setCellValue(contract.getCreditAmount().doubleValue());
            creditAmountCell.setCellStyle(moneyStyle);

            Cell exposureAmountCell = row.createCell(6);
            exposureAmountCell.setCellValue(contract.getExposureAmount().doubleValue());
            exposureAmountCell.setCellStyle(moneyStyle);

            Cell creditBalanceCell = row.createCell(7);
            creditBalanceCell.setCellValue(contract.getCreditBalance().doubleValue());
            creditBalanceCell.setCellStyle(moneyStyle);

            Cell exposureBalanceCell = row.createCell(8);
            exposureBalanceCell.setCellValue(contract.getExposureBalance().doubleValue());
            exposureBalanceCell.setCellStyle(moneyStyle);

            if (contract.getNextReviewDate() != null) {
                row.createCell(9).setCellValue(contract.getNextReviewDate().format(DATE_FORMATTER));
            } else {
                row.createCell(9).setCellValue("未设置");
            }

            // 获取业务合同数量
            Long businessCount = businessContractRepository.countByCreditContractContractId(contract.getContractId());
            row.createCell(10).setCellValue(businessCount);

            // 累加总计
            totalCreditAmount = totalCreditAmount.add(contract.getCreditAmount());
            totalExposureAmount = totalExposureAmount.add(contract.getExposureAmount());
            totalCreditBalance = totalCreditBalance.add(contract.getCreditBalance());
            totalExposureBalance = totalExposureBalance.add(contract.getExposureBalance());
        }

        // 添加总计行
        Row totalRow = sheet.createRow(rowNum);
        totalRow.createCell(2).setCellValue("总计");

        Cell totalCreditAmountCell = totalRow.createCell(5);
        totalCreditAmountCell.setCellValue(totalCreditAmount.doubleValue());
        totalCreditAmountCell.setCellStyle(moneyStyle);

        Cell totalExposureAmountCell = totalRow.createCell(6);
        totalExposureAmountCell.setCellValue(totalExposureAmount.doubleValue());
        totalExposureAmountCell.setCellStyle(moneyStyle);

        Cell totalCreditBalanceCell = totalRow.createCell(7);
        totalCreditBalanceCell.setCellValue(totalCreditBalance.doubleValue());
        totalCreditBalanceCell.setCellStyle(moneyStyle);

        Cell totalExposureBalanceCell = totalRow.createCell(8);
        totalExposureBalanceCell.setCellValue(totalExposureBalance.doubleValue());
        totalExposureBalanceCell.setCellStyle(moneyStyle);

        autoSizeColumns(sheet, headers.length);
    }

    /**
     * 创建额度合同基本信息
     */
    private int createCreditContractBasicInfo(Sheet sheet, CreditContractExportDTO exportData,
                                              CellStyle headerStyle, CellStyle boldStyle,
                                              CellStyle moneyStyle, int startRow) {
        int rowNum = startRow;

        // 标题
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("额度合同基本信息");
        titleCell.setCellStyle(headerStyle);

        // 基本信息
        String[][] basicInfo = {
                {"合同号", exportData.getContractNumber()},
                {"公司名称", exportData.getCompanyName()},
                {"起始日期", exportData.getStartDate().format(DATE_FORMATTER)},
                {"结束日期", exportData.getEndDate().format(DATE_FORMATTER)},
                {"下次年审日期", exportData.getNextReviewDate() != null ?
                        exportData.getNextReviewDate().format(DATE_FORMATTER) : "未设置"}
        };

        for (String[] info : basicInfo) {
            Row row = sheet.createRow(rowNum++);
            Cell labelCell = row.createCell(0);
            labelCell.setCellValue(info[0]);
            labelCell.setCellStyle(boldStyle);

            row.createCell(1).setCellValue(info[1]);
        }

        // 金额信息
        String[][] amountInfo = {
                {"额度金额", exportData.getCreditAmount().toString()},
                {"敞口金额", exportData.getExposureAmount().toString()},
                {"额度余额", exportData.getCreditBalance().toString()},
                {"敞口余额", exportData.getExposureBalance().toString()}
        };

        for (String[] info : amountInfo) {
            Row row = sheet.createRow(rowNum++);
            Cell labelCell = row.createCell(0);
            labelCell.setCellValue(info[0]);
            labelCell.setCellStyle(boldStyle);

            Cell valueCell = row.createCell(1);
            valueCell.setCellValue(Double.parseDouble(info[1]));
            valueCell.setCellStyle(moneyStyle);
        }

        return rowNum;
    }

    /**
     * 创建业务合同表格
     */
    private int createBusinessContractsTable(Sheet sheet, CreditContractExportDTO exportData,
                                             CellStyle headerStyle, CellStyle moneyStyle, int startRow) {
        int rowNum = startRow;

        // 业务合同标题
        Row businessTitleRow = sheet.createRow(rowNum++);
        Cell businessTitleCell = businessTitleRow.createCell(0);
        businessTitleCell.setCellValue("业务合同列表 (" + exportData.getBusinessContracts().size() + " 笔)");
        businessTitleCell.setCellStyle(headerStyle);

        if (exportData.getBusinessContracts().isEmpty()) {
            Row emptyRow = sheet.createRow(rowNum++);
            emptyRow.createCell(0).setCellValue("暂无业务合同");
            return rowNum;
        }

        // 业务合同表头
        Row businessHeaderRow = sheet.createRow(rowNum++);
        String[] businessHeaders = {"业务合同号", "业务分类", "起始日期", "结束日期", "业务金额", "敞口金额"};

        for (int i = 0; i < businessHeaders.length; i++) {
            Cell cell = businessHeaderRow.createCell(i);
            cell.setCellValue(businessHeaders[i]);
            cell.setCellStyle(headerStyle);
        }

        // 业务合同数据
        BigDecimal totalBusinessAmount = BigDecimal.ZERO;
        BigDecimal totalExposureAmount = BigDecimal.ZERO;

        for (CreditContractExportDTO.BusinessContractExportDTO business : exportData.getBusinessContracts()) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(business.getContractNumber());
            row.createCell(1).setCellValue(business.getCategoryName());
            row.createCell(2).setCellValue(business.getStartDate().format(DATE_FORMATTER));
            row.createCell(3).setCellValue(business.getEndDate().format(DATE_FORMATTER));

            Cell businessAmountCell = row.createCell(4);
            businessAmountCell.setCellValue(business.getBusinessAmount().doubleValue());
            businessAmountCell.setCellStyle(moneyStyle);

            Cell exposureAmountCell = row.createCell(5);
            exposureAmountCell.setCellValue(business.getExposureAmount().doubleValue());
            exposureAmountCell.setCellStyle(moneyStyle);

            totalBusinessAmount = totalBusinessAmount.add(business.getBusinessAmount());
            totalExposureAmount = totalExposureAmount.add(business.getExposureAmount());
        }

        // 添加小计行
        Row subtotalRow = sheet.createRow(rowNum++);
        subtotalRow.createCell(3).setCellValue("小计");

        Cell subtotalBusinessCell = subtotalRow.createCell(4);
        subtotalBusinessCell.setCellValue(totalBusinessAmount.doubleValue());
        subtotalBusinessCell.setCellStyle(moneyStyle);

        Cell subtotalExposureCell = subtotalRow.createCell(5);
        subtotalExposureCell.setCellValue(totalExposureAmount.doubleValue());
        subtotalExposureCell.setCellStyle(moneyStyle);

        return rowNum;
    }

    /**
     * 创建表头样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * 创建粗体样式
     */
    private CellStyle createBoldStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    /**
     * 创建金额样式
     */
    private CellStyle createMoneyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
        return style;
    }

    /**
     * 自动调整列宽
     */
    private void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * 获取安全的sheet名称（Excel sheet名称有长度和字符限制）
     */
    private String getSafeSheetName(String proposedName) {
        // 替换非法字符
        String safeName = proposedName.replaceAll("[\\\\/*\\[\\]:?]", "_");
        // 限制长度（Excel sheet名称最大31字符）
        if (safeName.length() > 31) {
            safeName = safeName.substring(0, 31);
        }
        return safeName;
    }
}