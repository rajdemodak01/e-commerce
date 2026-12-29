
package com.tcs.ecommerce.provider.business.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrUpdateBusinessRequest {

    // Business details
    @NotBlank(message = "Business name is required")
    @Size(max = 200)
    private String businessName;

    // Business information
    private String description;

    @Email(message = "Enter a valid contact email")
    @Size(max = 255)
    private String contactEmail;

    @Size(max = 20)
    private String contactPhone;

    @NotBlank(message = "Address is required")
    @Size(max = 500)
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 100)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100)
    private String state;

    @NotBlank(message = "PIN code is required")
    @Size(max = 10)
    private String pinCode;

    @NotBlank(message = "Status is required")
    @Size(max = 30)
    private String status;
}
