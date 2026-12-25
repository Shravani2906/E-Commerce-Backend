package com.shravani.ecommerce.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Double rating;
    private Integer quantity;
    private Long categoryId;
    private String categoryName;


}
