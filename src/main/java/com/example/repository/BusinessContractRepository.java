package com.example.repository;

import com.example.entity.BusinessContract;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessContractRepository extends JpaRepository<BusinessContract, Integer> {

    // 根据合同号查找
    Optional<BusinessContract> findByContractNumber(String contractNumber);

    // 根据额度合同ID查找
    List<BusinessContract> findByCreditContractContractId(Integer creditContractId);

    // 查找即将到期的业务合同
    List<BusinessContract> findByEndDateBetween(LocalDate start, LocalDate end);

    // 根据业务金额范围查找
    @Query("SELECT b FROM BusinessContract b WHERE b.businessAmount BETWEEN :min AND :max")
    List<BusinessContract> findByBusinessAmountRange(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    // 检查合同号是否已存在（排除当前合同）
    @Query("SELECT COUNT(b) > 0 FROM BusinessContract b WHERE b.contractNumber = :contractNumber AND b.businessContractId <> :businessContractId")
    boolean existsByContractNumberAndNotId(@Param("contractNumber") String contractNumber,
                                           @Param("businessContractId") Integer businessContractId);

    // 统计额度合同下的业务合同总金额
    @Query("SELECT COALESCE(SUM(b.businessAmount), 0) FROM BusinessContract b WHERE b.creditContract.contractId = :creditContractId")
    BigDecimal sumBusinessAmountByCreditContractId(@Param("creditContractId") Integer creditContractId);

    // 统计额度合同下的业务合同总敞口金额
    @Query("SELECT COALESCE(SUM(b.exposureAmount), 0) FROM BusinessContract b WHERE b.creditContract.contractId = :creditContractId")
    BigDecimal sumExposureAmountByCreditContractId(@Param("creditContractId") Integer creditContractId);

    // 统计额度合同下的业务合同总借款金额

    // 根据公司ID查找业务合同
    @Query("SELECT bc FROM BusinessContract bc WHERE bc.creditContract.company.companyId = :companyId")
    List<BusinessContract> findByCompanyId(@Param("companyId") Integer companyId);

    // 根据公司ID和业务金额范围查找
    @Query("SELECT bc FROM BusinessContract bc WHERE bc.creditContract.company.companyId = :companyId " +
            "AND bc.businessAmount BETWEEN :min AND :max")
    List<BusinessContract> findByCompanyIdAndBusinessAmountRange(
            @Param("companyId") Integer companyId,
            @Param("min") BigDecimal min,
            @Param("max") BigDecimal max);



    // 根据公司ID查找即将到期的业务合同
    @Query("SELECT bc FROM BusinessContract bc WHERE bc.creditContract.company.companyId = :companyId " +
            "AND bc.endDate BETWEEN :start AND :end")
    List<BusinessContract> findByCompanyIdAndEndDateBetween(
            @Param("companyId") Integer companyId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    // 统计公司下的业务合同总金额
    @Query("SELECT COALESCE(SUM(bc.businessAmount), 0) FROM BusinessContract bc " +
            "WHERE bc.creditContract.company.companyId = :companyId")
    BigDecimal sumBusinessAmountByCompanyId(@Param("companyId") Integer companyId);

    // 统计公司下的业务合同总敞口金额
    @Query("SELECT COALESCE(SUM(bc.exposureAmount), 0) FROM BusinessContract bc " +
            "WHERE bc.creditContract.company.companyId = :companyId")
    BigDecimal sumExposureAmountByCompanyId(@Param("companyId") Integer companyId);


    // 统计公司下的业务合同数量
    @Query("SELECT COUNT(bc) FROM BusinessContract bc " +
            "WHERE bc.creditContract.company.companyId = :companyId")
    Long countByCompanyId(@Param("companyId") Integer companyId);
    // 根据分类ID查找业务合同
    List<BusinessContract> findByCategoryCategoryId(Integer categoryId);

    // 根据公司ID和分类ID查找业务合同
    @Query("SELECT bc FROM BusinessContract bc WHERE bc.creditContract.company.companyId = :companyId " +
            "AND bc.category.categoryId = :categoryId")
    List<BusinessContract> findByCompanyIdAndCategoryId(
            @Param("companyId") Integer companyId,
            @Param("categoryId") Integer categoryId);

    // 根据分类ID统计业务合同总金额
    @Query("SELECT COALESCE(SUM(bc.businessAmount), 0) FROM BusinessContract bc " +
            "WHERE bc.category.categoryId = :categoryId")
    BigDecimal sumBusinessAmountByCategoryId(@Param("categoryId") Integer categoryId);

    // 根据分类ID统计业务合同总敞口金额
    @Query("SELECT COALESCE(SUM(bc.exposureAmount), 0) FROM BusinessContract bc " +
            "WHERE bc.category.categoryId = :categoryId")
    BigDecimal sumExposureAmountByCategoryId(@Param("categoryId") Integer categoryId);


    // 根据分类ID统计业务合同数量
    @Query("SELECT COUNT(bc) FROM BusinessContract bc " +
            "WHERE bc.category.categoryId = :categoryId")
    Long countByCategoryId(@Param("categoryId") Integer categoryId);

    BusinessContract findBusinessContractByContractNumber(String contractNumber);
    // 根据起始日期范围查询
    List<BusinessContract> findByStartDateBetween(LocalDate startDateFrom, LocalDate startDateTo);

    @Query("SELECT COUNT(bc) FROM BusinessContract bc WHERE bc.creditContract.contractId = :contractId")
    Long countByCreditContractContractId(int contractId);

    @Modifying
    @Transactional
    @Query("DELETE FROM BusinessContract bc where bc.creditContract.contractId = :contractId")
    void deleteByCreditContractContractId(@Param("contractId") Integer contractId);
}