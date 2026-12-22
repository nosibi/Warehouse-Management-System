package com.nosibi.wms.service;

import com.nosibi.wms.common.exception.AlreadyExistsException;
import com.nosibi.wms.member.Member;
import com.nosibi.wms.member.MemberRepository;
import com.nosibi.wms.member.MemberRole;
import com.nosibi.wms.member.MemberStatus;
import com.nosibi.wms.product.Product;
import com.nosibi.wms.product.ProductRepository;
import com.nosibi.wms.product.ProductService;
import com.nosibi.wms.product.ProductStatus;
import com.nosibi.wms.product.dto.ProductRequest;
import com.nosibi.wms.product.dto.ProductResponse;
import com.nosibi.wms.security.principal.MemberPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static com.nosibi.wms.member.MemberRole.*;
import static com.nosibi.wms.member.MemberStatus.*;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ProductServiceTest {

    @Autowired
    private ProductService productService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private MemberRepository memberRepository;

    @AfterEach
    void afterEach() {
        productRepository.deleteAll();
    }

    /* [1] 상품 등록 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void registerProduct() {
        //given
        ProductRequest productRequest = new ProductRequest("ELC-001A","Laptop", "R");

        //when
        productService.registerProduct(productRequest);

        //then
        Product product = productRepository.findBySku(productRequest.getSku()).orElseThrow();

        assertThat(product.getSku()).isEqualTo("ELC-001A");
        assertThat(product.getName()).isEqualTo("Laptop");
        assertThat(product.getUnit()).isEqualTo("R");
        assertThat(product.getStatus()).isEqualTo(ProductStatus.ACTIVE);
    }

    /* [2] 동일한 SKU로 상품 등록 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void registerException(){
        //given
        ProductRequest productRequest1 = new ProductRequest("ELC-001A","Laptop", "R");
        ProductRequest productRequest2 = new ProductRequest("ELC-001A","Laptop", "R");

        //when
        productService.registerProduct(productRequest1);

        //then
        assertThatThrownBy(()->productService.registerProduct(productRequest2)).isInstanceOf(AlreadyExistsException.class);
    }

    /* [3] 상품 정보 수정 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void updateProduct() {
        //given
        Product product = productRepository.save(new Product("ELC-001A", "Laptop", "R"));
        ProductRequest updateRequest = new ProductRequest("ELC-001B", "Laptop", "R");

        //when
        productService.updateProduct(product.getId(), updateRequest);

        //then
        Product findProduct = productRepository.findById(product.getId()).orElseThrow();
        assertThat(findProduct.getSku()).isEqualTo("ELC-001B");
        assertThat(findProduct.getName()).isEqualTo("Laptop");
        assertThat(findProduct.getUnit()).isEqualTo("R");
    }

    /* [4] 상품 삭제 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteProduct() {
        //given
        Product product = productRepository.save(new Product("ELC-001A", "Laptop", "R"));

        //when
        productService.deleteProduct(product.getId());

        //then
        assertThat(productRepository.findById(product.getId()).get().getStatus()).isEqualTo(ProductStatus.INACTIVE);
    }

    /* [5] 단건 상품 조회 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void findProduct() {
        //given
        Product product = productRepository.save(new Product("ELC-001A", "Laptop", "R"));

        //when
        ProductResponse productResponse = productService.findProduct(product.getId());

        //then
        assertThat(productResponse.getId()).isEqualTo(product.getId());
        assertThat(productResponse.getSku()).isEqualTo(product.getSku());
        assertThat(productResponse.getSku()).isEqualTo(product.getSku());
        assertThat(productResponse.getName()).isEqualTo(product.getName());
    }

    /* [6] 일반 사용자의 활성 상품 목록 조회 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void findAllActiveProductsByUser() {
        //given
        Product activeProduct1 = productRepository.save(new Product("ELC-001A", "Laptop", "R"));
        Product activeProduct2 = productRepository.save(new Product("ELE-001B", "Laptop", "R"));
        Product deleteProduct = productRepository.save(new Product("ELE-001C", "Laptop", "R"));

        productService.deleteProduct(deleteProduct.getId());

        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by("id").ascending());

        Member member = memberRepository.save(new Member("user", "1234", "일반 사용자", USER, APPROVED));
        MemberPrincipal principal = new MemberPrincipal(member);
        TestSecurityContextHolder.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        principal,null,principal.getAuthorities()
                )
        );

        //when
        Page<ProductResponse> list = productService.findAllActiveProducts(pageRequest);

        //then
        assertThat(list.getTotalElements()).isEqualTo(2);
    }

    /* [7] 창고 담당자의 활성 상품 목록 조회 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void findAllActiveProductsByWarehouseManager() {
        //given
        Product activeProduct1 = productRepository.save(new Product("ELC-001A", "Laptop", "R"));
        Product activeProduct2 = productRepository.save(new Product("ELE-001B", "Laptop", "R"));
        Product deleteProduct = productRepository.save(new Product("ELE-001C", "Laptop", "R"));

        productService.deleteProduct(deleteProduct.getId());

        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by("id").ascending());

        Member member = memberRepository.save(new Member("manager", "1234", "창고 담당자", WAREHOUSE_MANAGER, APPROVED));
        MemberPrincipal principal = new MemberPrincipal(member);
        TestSecurityContextHolder.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        principal,null,principal.getAuthorities()
                )
        );

        //when
        Page<ProductResponse> list = productService.findAllActiveProducts(pageRequest);

        //then
        assertThat(list.getTotalElements()).isEqualTo(2);
    }
}