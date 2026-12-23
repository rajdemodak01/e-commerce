package com.tcs.ecommerce.provider.business.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class BusinessDetailsResponse {
    private UUID id;
    private UUID userId;
    private String businessName;

    // Business information
    private UUID businessInformationId;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String city;
    private String state;
    private String pinCode;
    private String status;

    // Audit details
    private Long version;
    private LocalDateTime lastUpdatedAt;
}
