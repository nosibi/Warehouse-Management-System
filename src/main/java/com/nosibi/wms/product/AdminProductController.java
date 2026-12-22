package com.nosibi.wms.product;

import com.nosibi.wms.product.dto.ProductRequest;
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
@RequestMapping("/api/v1/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "상품 등록 API")
    public ResponseEntity<ProductResponse> registerProduct(@RequestBody ProductRequest productRequest){
        ProductResponse productResponse = productService.registerProduct(productRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(productResponse);
    }

    @PutMapping("/{productId}")
    @Operation(summary = "상품 정보 수정 API")
    public ResponseEntity<Void> updateProduct(@PathVariable Long productId, @RequestBody ProductRequest productRequest){
        productService.updateProduct(productId, productRequest);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/{productId}")
    @Operation(summary = "상품 조회 API")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long productId){
        return ResponseEntity.status(HttpStatus.OK).body(productService.findProduct(productId));
    }

    @GetMapping
    @Operation(summary = "상품 전체 조회 API")
    public ResponseEntity<Page<ProductResponse>> getAllProducts(@ParameterObject Pageable pageable){
        Page<ProductResponse> products = productService.findAllProducts(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(products);
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "상품 삭제")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId){
        productService.deleteProduct(productId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
