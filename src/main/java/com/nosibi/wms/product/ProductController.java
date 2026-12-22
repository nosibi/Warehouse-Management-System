package com.nosibi.wms.product;

import com.nosibi.wms.product.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/{productId}")
    @Operation(summary = "활성화된 상품 조회 API")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long productId){
        return ResponseEntity.status(HttpStatus.OK).body(productService.findActiveProduct(productId));
    }

    @GetMapping
    @Operation(summary = "활성화된 상품 전체 조회 API")
    public ResponseEntity<Page<ProductResponse>> getAllProducts(@ParameterObject Pageable pageable){
        Page<ProductResponse> products = productService.findAllActiveProducts(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(products);
    }
}
