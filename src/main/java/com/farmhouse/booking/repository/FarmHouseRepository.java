package com.farmhouse.booking.repository;

import com.farmhouse.booking.entity.FarmHouse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FarmHouseRepository extends JpaRepository<FarmHouse,Long> {

    boolean existsByName(@NotBlank(message = "Name is required") @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters") String name);

    List<FarmHouse> findByCapacityGreaterThanEqual(Integer minCapacity);

    List<FarmHouse> findByPricePerNightBetween(Double minPrice, Double maxPrice);

    List<FarmHouse> findByLocationContainingIgnoreCase(String location);

    List<FarmHouse> findByIsAvailableTrue();
}

