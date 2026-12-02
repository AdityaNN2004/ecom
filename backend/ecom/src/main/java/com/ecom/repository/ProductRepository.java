package com.ecom.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecom.dto.ProductResponse;
import com.ecom.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long>,JpaSpecificationExecutor<Product> {

	List<Product> findByIsActiveTrue();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Product p where p.id = :id")
	Optional<Product> findByIdForUpdate(@Param("id") Long id);
//	Optional<ProductResponse> deleteProduct(Long id);
	@Query("select p from Product p where p.isActive=true and lower(p.name) like lower(concat('%',:keyword,'%'))")
	List<Product> searchProduct(@Param("keyword") String keyword);
}
