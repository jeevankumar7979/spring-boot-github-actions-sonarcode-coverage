package com.jeevankumar.app.service;

import com.jeevankumar.app.dto.ProductRequest;
import com.jeevankumar.app.entity.Product;
import com.jeevankumar.app.exception.ProductNotFoundException;
import com.jeevankumar.app.repository.ProductRepository;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public Product create(ProductRequest request) {
		return productRepository.save(new Product(
				request.name(),
				request.description(),
				request.price()));
	}

	@Transactional(readOnly = true)
	public List<Product> findAll() {
		return productRepository.findAll();
	}

	@Transactional(readOnly = true)
	public Product findById(Long id) {
		return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	public Product update(Long id, ProductRequest request) {
		Product product = findById(id);
		product.update(request.name(), request.description(), request.price());
		return productRepository.save(product);
	}

	public void delete(Long id) {
		Product product = findById(id);
		productRepository.delete(product);
	}
}
