
package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.CreateAddressRequest;
import com.shravani.ecommerce.dto.request.UpdateAddressRequest;
import com.shravani.ecommerce.dto.response.AddressResponse;
import com.shravani.ecommerce.exception.ResourceNotFoundException;
import com.shravani.ecommerce.model.Address;
import com.shravani.ecommerce.model.User;
import com.shravani.ecommerce.repository.AddressRepository;
import com.shravani.ecommerce.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(
            AddressRepository addressRepository,
            UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Address getAddress(Long addressId, User user) {
        return addressRepository.findByIdAndUser(addressId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
    }

    @Override
    public AddressResponse createAddress(
            String email, CreateAddressRequest request) {

        User user = getUser(email);

        Address address = new Address();
        address.setUser(user);
        address.setFullName(request.getFullName());
        address.setPhoneNumber(request.getPhoneNumber());
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setCountry(request.getCountry());

        if (request.isDefaultAddress()) {
            List<Address> addresses = addressRepository.findAllByUser(user);

            for (Address existingAddress : addresses) {
                existingAddress.setDefaultAddress(false);
            }
        }

        address.setDefaultAddress(request.isDefaultAddress());

        return mapToResponse(addressRepository.save(address));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAllAddresses(String email) {

        User user = getUser(email);

        return addressRepository.findAllByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(String email, Long addressId) {

        User user = getUser(email);
        Address address = getAddress(addressId, user);

        return mapToResponse(address);
    }

    @Override
    public AddressResponse updateAddress(
            String email, Long addressId, UpdateAddressRequest request) {

        User user = getUser(email);
        Address address = getAddress(addressId, user);

        address.setFullName(request.getFullName());
        address.setPhoneNumber(request.getPhoneNumber());
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setCountry(request.getCountry());

        return mapToResponse(addressRepository.save(address));
    }

    @Override
    public void deleteAddress(String email, Long addressId) {

        User user = getUser(email);
        Address address = getAddress(addressId, user);

        addressRepository.delete(address);
    }

    @Override
    public AddressResponse setDefaultAddress(String email, Long addressId) {

        User user = getUser(email);
        Address address = getAddress(addressId, user);

        List<Address> addresses = addressRepository.findAllByUser(user);

        for (Address existingAddress : addresses) {
            existingAddress.setDefaultAddress(false);
        }

        address.setDefaultAddress(true);

        return mapToResponse(addressRepository.save(address));
    }

    private AddressResponse mapToResponse(Address address) {

        AddressResponse response = new AddressResponse();

        response.setAddressId(address.getId());
        response.setFullName(address.getFullName());
        response.setPhoneNumber(address.getPhoneNumber());
        response.setAddressLine(address.getAddressLine());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setPincode(address.getPincode());
        response.setCountry(address.getCountry());
        response.setDefaultAddress(address.isDefaultAddress());

        return response;
    }
}
