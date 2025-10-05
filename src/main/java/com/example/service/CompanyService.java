package com.example.service;

import com.example.entity.Company;
import com.example.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Optional<Company> getCompanyById(Integer id) {
        return companyRepository.findById(id);
    }

    public Company createCompany(Company company) {
        return companyRepository.save(company);
    }

    public Company updateCompany(Integer id, Company companyDetails) {
        Optional<Company> companyData = companyRepository.findById(id);

        if (companyData.isPresent()) {
            Company company = companyData.get();
            company.setName(companyDetails.getName());
            return companyRepository.save(company);
        } else {
            return null;
        }
    }

    public boolean deleteCompany(Integer id) {
        try {
            companyRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Company> findCompaniesByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return companyRepository.findAll();
        }
        return companyRepository.findByNameContainingIgnoreCase(name);
    }
    public Optional<Company> findByName(String name) {
        return companyRepository.findByName(name);
    }
}