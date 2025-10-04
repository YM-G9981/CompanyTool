package com.example.repository;

import com.example.entity.CreditContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CreditContractRepository extends JpaRepository<CreditContract, Integer> {

    // 根据合同号查找
    Optional<CreditContract> findByContractNumber(String contractNumber);

    // 根据公司ID查找
    List<CreditContract> findByCompanyCompanyId(Integer companyId);

    // 查找即将到期的合同
    List<CreditContract> findByEndDateBetween(LocalDate start, LocalDate end);

    // 查找需要年审的合同
    List<CreditContract> findByNextReviewDateBetween(LocalDate start, LocalDate end);

    // 根据额度余额范围查找
    @Query("SELECT c FROM CreditContract c WHERE c.creditBalance BETWEEN :min AND :max")
    List<CreditContract> findByCreditBalanceRange(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    // 检查合同号是否已存在（排除当前合同）
    @Query("SELECT COUNT(c) > 0 FROM CreditContract c WHERE c.contractNumber = :contractNumber AND c.contractId <> :contractId")
    boolean existsByContractNumberAndNotId(@Param("contractNumber") String contractNumber,
                                           @Param("contractId") Integer contractId);

    @Query("SELECT c FROM CreditContract c JOIN FETCH c.company")
    List<CreditContract> findAllWithCompany();
}