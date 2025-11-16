package com.manvastra.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemRequest {

    private Long productId;
    private Integer quantity = 1;
    private String selectedSize;
    private String selectedColor;
    private String selectedFabric;
}