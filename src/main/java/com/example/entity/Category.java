package com.example.entity;

import lombok.Data;
import jakarta.persistence.*;

@Entity
@Table(name = "categories") // 指定数据库表名
@Data // Lombok注解，自动生成getter、setter、toString等方法
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 主键自增策略
    @Column(name = "category_id") // 映射到数据库表中的category_id字段
    private Integer categoryId;

    @Column(name = "name", nullable = false, length = 100) // 映射到name字段，非空，最大长度100
    private String name;

    // 无参构造器（JPA要求）
    public Category() {
    }

    // 带参构造器（方便创建对象）
    public Category(String name) {
        this.name = name;
    }

    // Lombok的@Data注解会自动生成以下方法：
    // getCategoryId(), setCategoryId(), getName(), setName()
    // equals(), hashCode(), toString()
}