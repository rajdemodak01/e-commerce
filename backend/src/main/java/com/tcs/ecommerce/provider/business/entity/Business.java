package com.tcs.ecommerce.provider.business.entity;

import com.tcs.ecommerce.common.entity.BaseEntity;
import com.tcs.ecommerce.identity.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "businesses")
public class Business extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @Column(name = "business_name", nullable = false, length = 200)
    private String businessName;

    @OneToOne(mappedBy = "business",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private BusinessInformation information;


    public void setInformation(BusinessInformation information) {
        this.information = information;
        if (information != null) {
            information.setBusiness(this);
        }
    }
}
