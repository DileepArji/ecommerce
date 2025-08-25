package com.ecommerce.order_command_service.mapper;

import com.ecommerce.order_command_service.dto.ShippingAddressDTO;
import com.ecommerce.order_command_service.model.ShippingAddress;


public class ShippingAddressMapper {

    public static ShippingAddressDTO toDto(ShippingAddress address) {
        if (address == null) return null;

        return ShippingAddressDTO.builder()
                .street(address.getStreet())
                .city(address.getCity())
                .state(address.getState())
                .zipCode(address.getZipCode())
                .country(address.getCountry())
                .build();
    }

    public static ShippingAddress toEntity(ShippingAddressDTO dto) {
        if (dto == null) return null;

        ShippingAddress address = new ShippingAddress();
        address.setStreet(dto.getStreet());
        address.setCity(dto.getCity());
        address.setState(dto.getState());
        address.setZipCode(dto.getZipCode());
        address.setCountry(dto.getCountry());

        return address;
    }
}
