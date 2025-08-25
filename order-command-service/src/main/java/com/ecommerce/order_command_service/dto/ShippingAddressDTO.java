package com.ecommerce.order_command_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShippingAddressDTO {

    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
}
