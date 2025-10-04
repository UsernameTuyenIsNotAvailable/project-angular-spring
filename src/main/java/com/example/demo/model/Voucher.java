package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Entity
@Table(name = "voucher")
public class Voucher {

    // Getter & Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 50)
    private String type;  // Discount / Free Shipping

    private Integer discount; // có thể null

    private LocalDate expiry;

    // Constructors
    public Voucher() {}

    public Voucher(String code, String type, Integer discount, LocalDate expiry) {
        this.code = code;
        this.type = type;
        this.discount = discount;
        this.expiry = expiry;
    }

}
