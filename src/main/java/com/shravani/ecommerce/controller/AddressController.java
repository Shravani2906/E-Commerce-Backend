package com.shravani.ecommerce.controller;

import com.shravani.ecommerce.dto.request.CreateAddressRequest;
import com.shravani.ecommerce.dto.request.UpdateAddressRequest;
import com.shravani.ecommerce.dto.response.AddressResponse;
import com.shravani.ecommerce.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public AddressResponse createAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateAddressRequest request) {

        return addressService.createAddress(
                userDetails.getUsername(), request);
    }

    @GetMapping
    public List<AddressResponse> getAllAddresses(
            @AuthenticationPrincipal UserDetails userDetails) {

        return addressService.getAllAddresses(userDetails.getUsername());
    }

    @GetMapping("/{addressId}")
    public AddressResponse getAddressById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        return addressService.getAddressById(
                userDetails.getUsername(), addressId);
    }

    @PutMapping("/{addressId}")
    public AddressResponse updateAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId,
            @Valid @RequestBody UpdateAddressRequest request) {

        return addressService.updateAddress(
                userDetails.getUsername(), addressId, request);
    }

    @DeleteMapping("/{addressId}")
    public String deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        addressService.deleteAddress(userDetails.getUsername(), addressId);
        return "Address deleted successfully";
    }

    @PutMapping("/{addressId}/default")
    public AddressResponse setDefaultAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) {

        return addressService.setDefaultAddress(
                userDetails.getUsername(), addressId);
    }
}
