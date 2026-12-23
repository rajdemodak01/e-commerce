package com.tcs.ecommerce.provider.business.mapper;

import com.tcs.ecommerce.identity.entity.User;
import com.tcs.ecommerce.provider.business.dto.request.CreateOrUpdateBusinessRequest;
import com.tcs.ecommerce.provider.business.dto.response.BusinessDetailsResponse;
import com.tcs.ecommerce.provider.business.entity.Business;
import com.tcs.ecommerce.provider.business.entity.BusinessInformation;
import org.springframework.stereotype.Component;

@Component
public class BusinessMapper {
    public Business toBusiness(CreateOrUpdateBusinessRequest request, User user) {
        Business business = new Business();
        business.setUser(user);
        business.setBusinessName(request.getBusinessName());
        return business;
    }

    public BusinessInformation toBusinessInformation(CreateOrUpdateBusinessRequest request) {
        BusinessInformation information = new BusinessInformation();
        information.setDescription(request.getDescription());
        information.setContactEmail(request.getContactEmail());
        information.setContactPhone(request.getContactPhone());
        information.setAddress(request.getAddress());
        information.setCity(request.getCity());
        information.setState(request.getState());
        information.setPinCode(request.getPinCode());
        information.setStatus(request.getStatus());
        return information;
    }

    public BusinessDetailsResponse toResponse(Business business) {
        BusinessInformation information = business.getInformation();
        BusinessDetailsResponse response = new BusinessDetailsResponse();
        //business details
        response.setId(business.getId());
        response.setUserId(business.getUser().getId());
        response.setBusinessName(business.getBusinessName());

        // Business information
        response.setBusinessInformationId(information.getId());
        response.setDescription(information.getDescription());
        response.setContactEmail(information.getContactEmail());
        response.setContactPhone(information.getContactPhone());
        response.setAddress(information.getAddress());
        response.setCity(information.getCity());
        response.setState(information.getState());
        response.setPinCode(information.getPinCode());
        response.setStatus(information.getStatus());

        // Audit details
        response.setVersion(business.getVersion());
        response.setLastUpdatedAt(business.getLastUpdatedAt());

        return response;
    }
}
