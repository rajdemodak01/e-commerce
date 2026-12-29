
package com.tcs.ecommerce.provider.business.controller;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.common.security.MockIdentityClient;
import com.tcs.ecommerce.provider.business.dto.request.CreateOrUpdateBusinessRequest;
import com.tcs.ecommerce.provider.business.dto.response.BusinessDetailsResponse;
import com.tcs.ecommerce.provider.business.service.BusinessService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/provider/businesses")
public class BusinessController {

    private final BusinessService businessService;
    private final MockIdentityClient identityClient;

    public BusinessController(
            BusinessService businessService,
            MockIdentityClient identityClient
    ) {
        this.businessService = businessService;
        this.identityClient = identityClient;
    }

    @PostMapping("/add")
    public ResponseEntity<BusinessDetailsResponse> createBusiness(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody CreateOrUpdateBusinessRequest request
    ) {

        AuthenticatedUser user =
                identityClient.getCurrentUser(authorization);
        

        BusinessDetailsResponse response =
                businessService.createBusiness(request, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<BusinessDetailsResponse> getMyBusiness(
            @RequestHeader("Authorization") String authorization
    ) {

        AuthenticatedUser user =
                identityClient.getCurrentUser(authorization);

        return ResponseEntity.ok(
                businessService.getMyBusiness(user.getId())
        );
    }

    @PostMapping("/set")
    public ResponseEntity<BusinessDetailsResponse> updateBusiness(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody CreateOrUpdateBusinessRequest request
    ) {

        AuthenticatedUser user =
                identityClient.getCurrentUser(authorization);

        return ResponseEntity.ok(
                businessService.updateBusiness(request, user.getId())
        );
    }
}
