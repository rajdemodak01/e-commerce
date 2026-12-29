package com.tcs.ecommerce.provider.business.service;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.identity.entity.User;
import com.tcs.ecommerce.identity.repository.UserRepository;
import com.tcs.ecommerce.provider.business.dto.request.CreateOrUpdateBusinessRequest;
import com.tcs.ecommerce.provider.business.dto.response.BusinessDetailsResponse;
import com.tcs.ecommerce.provider.business.entity.Business;
import com.tcs.ecommerce.provider.business.entity.BusinessInformation;
import com.tcs.ecommerce.provider.business.mapper.BusinessMapper;
import com.tcs.ecommerce.provider.business.repository.BusinessInformationRepository;
import com.tcs.ecommerce.provider.business.repository.BusinessRepository;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
public class BusinessService {
    private final BusinessRepository businessRepository;
    private final BusinessInformationRepository businessInformationRepository;
    private final UserRepository userRepository;
    private final BusinessMapper businessMapper;

    @Transactional
    public BusinessDetailsResponse createBusiness(CreateOrUpdateBusinessRequest request, AuthenticatedUser authUser) {

        UUID userId = authUser.getId();
       
        if (businessRepository.existsByUser_Id(userId)) {
            throw new IllegalStateException("User already has a business");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalStateException("User does not exist in the database"));
        Business business = businessMapper.toBusiness(request, user);
        BusinessInformation information = businessMapper.toBusinessInformation(request);
        business.setInformation(information);
        businessRepository.save(business);
        return businessMapper.toResponse(business);
    }

    @Transactional(readOnly = true)
    public BusinessDetailsResponse getMyBusiness(UUID userId) {

        Business business = businessRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new IllegalStateException("Business not found"));

        return businessMapper.toResponse(business);
    }

    @Transactional
    public BusinessDetailsResponse updateBusiness(
            CreateOrUpdateBusinessRequest request,
            UUID userId
    ) {
        Business business = businessRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new IllegalStateException("Business not found"));

        BusinessInformation information = business.getInformation();

        business.setBusinessName(request.getBusinessName());

        information.setDescription(request.getDescription());
        information.setContactEmail(request.getContactEmail());
        information.setContactPhone(request.getContactPhone());
        information.setAddress(request.getAddress());
        information.setCity(request.getCity());
        information.setState(request.getState());
        information.setPinCode(request.getPinCode());
        information.setStatus(request.getStatus());

        businessRepository.save(business);

        return businessMapper.toResponse(business);
    }

}
