package com.jeevankumar.app.mapper;

import com.jeevankumar.app.dto.ProductResponse;
import com.jeevankumar.app.entity.Product;

public final class ProductMapper {

	private ProductMapper() {
	}

	public static ProductResponse toResponse(Product product) {
		return new ProductResponse(
				product.getId(),
				product.getName(),
				product.getDescription(),
				product.getPrice());
	}
}
