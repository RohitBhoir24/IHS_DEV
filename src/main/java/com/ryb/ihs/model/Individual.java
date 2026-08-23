package com.ryb.ihs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "DC_INDIVIDUAL")
@Getter
@Setter
@NoArgsConstructor
public class Individual extends AuditableEntity {

    @Column(name = "NAME", nullable = false)
    private String name;

    @Column(name = "AADHAAR", nullable = false, unique = true, length = 12)
    private String aadhaar;

    @Column(name = "AGE", nullable = false)
    private Integer age;

    @Column(name = "ADDRESS", nullable = false, length = 500)
    private String address;

    @Column(name = "CITY", nullable = false, length = 100)
    private String city;

    @Column(name = "STATE", nullable = false, length = 100)
    private String state;

    @Column(name = "ZIP", nullable = false, length = 20)
    private String zip;
}
