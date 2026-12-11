package com.hmagro.plough;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ProductBomRepository extends JpaRepository<ProductBom,Long> {
 Optional<ProductBom> findByProductModelIgnoreCase(String productModel);
}
