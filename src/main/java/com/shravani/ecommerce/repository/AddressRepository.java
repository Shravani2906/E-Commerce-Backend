package com.shravani.ecommerce.repository;

import com.shravani.ecommerce.model.Address;
import com.shravani.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByUser(User user);

    Optional<Address> findByIdAndUser(Long id, User user);

    boolean existsByUserAndDefaultAddressTrue(User user);
}
