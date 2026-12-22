package com.nosibi.wms.product;

import com.nosibi.wms.common.exception.AlreadyExistsException;
import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.product.dto.ProductRequest;
import com.nosibi.wms.product.dto.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import static com.nosibi.wms.product.ProductStatus.*;
import static com.nosibi.wms.product.ProductStatus.ACTIVE;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse registerProduct(ProductRequest createRequest){
        Product product = new Product(
                createRequest.getSku(),
                createRequest.getName(),
                createRequest.getUnit());
        if(productRepository.existsBySku(product.getSku())){
            throw new AlreadyExistsException("이미 존재하는 상품입니다. 상품 일련번호 = " + product.getSku());
        }
        return productRepository.save(product).convert();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void updateProduct(Long id, ProductRequest updateRequest){
        Product product = productRepository.findById(id).orElseThrow(()->new NotFoundException("상품을 찾을 수 없습니다. id = " + id));
        if(productRepository.existsBySkuAndIdNot(updateRequest.getSku(),id)){
            throw new AlreadyExistsException("이미 존재하는 상품입니다. 상품 일련번호 = " + updateRequest.getSku());
        }
        product.updateProductInfo(updateRequest);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteProduct(Long id){
        Product product = productRepository.findById(id).orElseThrow(() -> new NotFoundException("상품을 찾을 수 없습니다. id = " + id));
        product.softDelete();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse findProduct(Long id){
        Product product = productRepository.findById(id).orElseThrow(()->new NotFoundException("상품을 찾을 수 없습니다. id = " + id));
        return product.convert();
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_MANAGER','USER')")
    public ProductResponse findActiveProduct(Long id){
        Product product = productRepository.findById(id).orElseThrow(()->new NotFoundException("상품을 찾을 수 없습니다. id = " + id));
        if (product.getStatus() == ACTIVE){
            return product.convert();
        }
        return null;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<ProductResponse> findAllProducts(Pageable pageable){
        return productRepository.findAll(pageable).map(Product::convert);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_MANAGER','USER')")
    public Page<ProductResponse> findAllActiveProducts(Pageable pageable){
        return productRepository.findAllByStatus(ACTIVE,pageable).map(Product::convert);
    }

}
