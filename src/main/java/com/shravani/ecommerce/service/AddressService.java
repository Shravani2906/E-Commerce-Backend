package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.CreateAddressRequest;
import com.shravani.ecommerce.dto.request.UpdateAddressRequest;
import com.shravani.ecommerce.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {

    AddressResponse createAddress(String email, CreateAddressRequest request);

    List<AddressResponse> getAllAddresses(String email);

    AddressResponse getAddressById(String email, Long addressId);

    AddressResponse updateAddress(
            String email, Long addressId, UpdateAddressRequest request);

    void deleteAddress(String email, Long addressId);

    AddressResponse setDefaultAddress(String email, Long addressId);
}
