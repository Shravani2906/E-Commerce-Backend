package com.shravani.ecommerce.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddToCartRequest {

    @NotNull
    private Long productId;

    @NotNull
    @Min(1)  /* @Min(1): Prevents zero or negative quantities. */
    private Integer quantity;
}
