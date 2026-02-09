package com.farmhouse.booking.service;

import com.farmhouse.booking.dto.FarmHouseDTO;
import com.farmhouse.booking.dto.FarmHouseResponseDTO;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public interface FarmHouseService {
    FarmHouseResponseDTO createFarmHouse(FarmHouseDTO farmHouseDTO);

    FarmHouseResponseDTO getFarmHouseById(Long id);

    List<FarmHouseResponseDTO> getAllFarmHouses();

    FarmHouseResponseDTO updateFarmHouse(Long id, FarmHouseDTO farmHouseDTO);

    void deleteFarmHouse(Long id);

    List<FarmHouseResponseDTO> getAvailableFarmHouses();

    List<FarmHouseResponseDTO> searchByLocation(String location);

    List<FarmHouseResponseDTO> filterByPriceRange(Double minPrice, Double maxPrice);

    List<FarmHouseResponseDTO> filterByCapacity(Integer minCapacity);
}
