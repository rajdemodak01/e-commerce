package com.tcs.ecommerce.provider.business.entity;

import com.tcs.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "businesses_information")
public class BusinessInformation extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "business_id",
            nullable = false,
            unique = true
    )
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Business business;

    @Column(name = "description")
    private String description;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "address", nullable = false, length = 500)
    private String address;
    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(name = "pin_code", nullable = false, length = 10)
    private String pinCode;

    @Column(nullable = false, length = 30)
    private String status;


}
