package com.nosibi.wms.member;

import com.nosibi.wms.common.BaseEntity;
import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.member.dto.MemberUpdate;
import com.nosibi.wms.stockmovement.StockMovement;
import com.nosibi.wms.warehouse.WarehouseAssignment;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Table(uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_member",
                columnNames = {"loginId", "password"})
})
public class Member extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String loginId;

    private String password;

    private String name;

    @Enumerated(EnumType.STRING)
    private MemberRole role;

    @Enumerated(EnumType.STRING)
    private MemberStatus status;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<StockMovement> stockMovements = new ArrayList<>();

    @OneToMany(mappedBy = "member",  cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WarehouseAssignment> warehouseAssignments = new ArrayList<>();

    public Member(String loginId, String password, String name, MemberRole role, MemberStatus status) {
        this.loginId = loginId;
        this.password = password;
        this.name = name;
        this.role = role;
        this.status = status;
        this.setCreatedAt(LocalDateTime.now());
    }

    public static Member createUser(MemberRequest createRequest, PasswordEncoder passwordEncoder) {
        return new Member(createRequest.getLoginId(), passwordEncoder.encode(createRequest.getPassword()), createRequest.getName(), MemberRole.USER, MemberStatus.PENDING);
    }

    public static Member createAdmin(MemberRequest createRequest, PasswordEncoder passwordEncoder) {
        return new Member(createRequest.getLoginId(), passwordEncoder.encode(createRequest.getPassword()), createRequest.getName(), MemberRole.ADMIN, MemberStatus.APPROVED);
    }

    public void update(MemberUpdate updateRequest, PasswordEncoder passwordEncoder) {
        if(updateRequest.getPassword() != null){
            this.password = passwordEncoder.encode(updateRequest.getPassword());
        }
        if(updateRequest.getName() != null){
            this.name = updateRequest.getName();
        }
        this.setUpdatedAt(LocalDateTime.now());
    }

    public void acceptMember(){
        this.status = MemberStatus.APPROVED;
    }

    public void grantManager(){
        this.role = MemberRole.WAREHOUSE_MANAGER;
    }

    public void resetUser(){
        this.role = MemberRole.USER;
    }

    public void softDelete(){
        this.status = MemberStatus.WITHDRAWN;
    }

    public void encodePassword(PasswordEncoder passwordEncoder, String password){
        this.password = passwordEncoder.encode(password);
    }

    public MemberResponse convert(){
        return new MemberResponse(
                this.id,
                this.loginId,
                this.name,
                this.role,
                this.status,
                this.getCreatedAt(),
                this.getUpdatedAt(),
                null);
    }

    public MemberResponse convert(List<WarehouseResponse> warehouseResponses){
        return new MemberResponse(
                this.id,
                this.loginId,
                this.name,
                this.role,
                this.status,
                this.getCreatedAt(),
                this.getUpdatedAt(),
                warehouseResponses
        );
    }
}
