package com.example.demo.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long id;
    private Long customerId;
    private Long productId;
    private String customerName;
    private String productName;
    private Integer quantity;
    private LocalDate orderDate;
    private String address; // <-- thêm địa chỉ
    private ProductDto product;
}
