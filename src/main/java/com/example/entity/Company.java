package com.example.entity;

import lombok.Data;
import jakarta.persistence.*;

@Entity
@Table(name = "companies") // 指定数据库表名
@Data // Lombok注解，自动生成getter、setter、toString等方法
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 主键自增策略
    @Column(name = "companyId") // 映射到数据库表中的id字段
    private Integer companyId;

    @Column(name = "name", nullable = false, length = 100) // 映射到name字段，非空，最大长度100
    private String name;

    // 无参构造器（JPA要求）
    public Company() {
    }

    // 带参构造器（方便创建对象）
    public Company(String name) {
        this.name = name;
    }

    // Lombok的@Data注解会自动生成以下方法：
    // getId(), setId(), getName(), setName()
    // equals(), hashCode(), toString()
}