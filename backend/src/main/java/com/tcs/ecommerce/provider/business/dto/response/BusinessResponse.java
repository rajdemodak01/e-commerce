package com.tcs.ecommerce.provider.business.dto.response;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class BusinessResponse {
    private UUID id;
    private UUID userId;
    private String businessName;
    private Long version;
    private LocalDateTime lastUpdatedAt;


}
