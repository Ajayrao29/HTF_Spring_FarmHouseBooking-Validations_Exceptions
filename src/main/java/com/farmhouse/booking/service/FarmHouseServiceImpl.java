package com.farmhouse.booking.service;

import com.farmhouse.booking.dto.FarmHouseDTO;
import com.farmhouse.booking.dto.FarmHouseResponseDTO;
import com.farmhouse.booking.entity.FarmHouse;
import com.farmhouse.booking.exceptions.DuplicateResourceException;
import com.farmhouse.booking.exceptions.ResourceNotFoundException;
import com.farmhouse.booking.repository.FarmHouseRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FarmHouseServiceImpl implements FarmHouseService {
    private final FarmHouseRepository farmHouseRepository;

    @Autowired
    public FarmHouseServiceImpl(FarmHouseRepository farmHouseRepository) {
        this.farmHouseRepository = farmHouseRepository;
    }

    @Override
    public FarmHouseResponseDTO createFarmHouse(FarmHouseDTO farmHouseDTO) {
        // Check if farm house with same name already exists
        if (farmHouseRepository.existsByName(farmHouseDTO.getName())) {
            throw new DuplicateResourceException("FarmHouse", "name", farmHouseDTO.getName());
        }

        // Validate date range
        validateDateRange(farmHouseDTO.getAvailableFrom(), farmHouseDTO.getAvailableTo());

        // Convert DTO to Entity
        FarmHouse farmHouse = convertToEntity(farmHouseDTO);

        // Save to database
        FarmHouse savedFarmHouse = farmHouseRepository.save(farmHouse);

        // Convert Entity to Response DTO
        return convertToResponseDTO(savedFarmHouse);
    }

    @Override
    public FarmHouseResponseDTO getFarmHouseById(Long id) {
        FarmHouse farmHouse = farmHouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FarmHouse", "id", id));

        return convertToResponseDTO(farmHouse);
    }

    @Override
    public List<FarmHouseResponseDTO> getAllFarmHouses() {
        List<FarmHouse> farmHouses = farmHouseRepository.findAll();

        return farmHouses.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public FarmHouseResponseDTO updateFarmHouse(Long id, FarmHouseDTO farmHouseDTO) {
        FarmHouse existingFarmHouse = farmHouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FarmHouse", "id", id));

        // Check if name is being changed and if new name already exists
        if (!existingFarmHouse.getName().equals(farmHouseDTO.getName()) &&
                farmHouseRepository.existsByName(farmHouseDTO.getName())) {
            throw new DuplicateResourceException("FarmHouse", "name", farmHouseDTO.getName());
        }

        // Validate date range
        validateDateRange(farmHouseDTO.getAvailableFrom(), farmHouseDTO.getAvailableTo());

        // Update fields
        existingFarmHouse.setName(farmHouseDTO.getName());
        existingFarmHouse.setLocation(farmHouseDTO.getLocation());
        existingFarmHouse.setCapacity(farmHouseDTO.getCapacity());
        existingFarmHouse.setPricePerNight(farmHouseDTO.getPricePerNight());
        existingFarmHouse.setAvailableFrom(farmHouseDTO.getAvailableFrom());
        existingFarmHouse.setAvailableTo(farmHouseDTO.getAvailableTo());
        existingFarmHouse.setIsAvailable(farmHouseDTO.getIsAvailable());
        existingFarmHouse.setContactEmail(farmHouseDTO.getContactEmail());
        existingFarmHouse.setContactPhone(farmHouseDTO.getContactPhone());
        existingFarmHouse.setUpdatedAt(LocalDateTime.now());

        FarmHouse updatedFarmHouse = farmHouseRepository.save(existingFarmHouse);

        return convertToResponseDTO(updatedFarmHouse);
    }

    @Override
    public void deleteFarmHouse(Long id) {
        FarmHouse farmHouse = farmHouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FarmHouse", "id", id));

        farmHouseRepository.delete(farmHouse);
    }

    @Override
    public List<FarmHouseResponseDTO> getAvailableFarmHouses() {
        List<FarmHouse> availableFarmHouses = farmHouseRepository.findByIsAvailableTrue();

        return availableFarmHouses.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmHouseResponseDTO> searchByLocation(String location) {
        List<FarmHouse> farmHouses = farmHouseRepository.findByLocationContainingIgnoreCase(location);

        return farmHouses.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmHouseResponseDTO> filterByPriceRange(Double minPrice, Double maxPrice) {
        if (minPrice == null) minPrice = 0.0;
        if (maxPrice == null) maxPrice = Double.MAX_VALUE;

        if (minPrice < 0 || maxPrice < 0) {
            throw new ValidationException("Price cannot be negative");
        }

        if (minPrice > maxPrice) {
            throw new ValidationException("Minimum price cannot be greater than maximum price");
        }

        List<FarmHouse> farmHouses = farmHouseRepository.findByPricePerNightBetween(minPrice, maxPrice);

        return farmHouses.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmHouseResponseDTO> filterByCapacity(Integer minCapacity) {
        if (minCapacity == null || minCapacity < 1) {
            throw new ValidationException("Minimum capacity must be at least 1");
        }

        List<FarmHouse> farmHouses = farmHouseRepository.findByCapacityGreaterThanEqual(minCapacity);

        return farmHouses.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    private void validateDateRange(LocalDateTime availableFrom, LocalDateTime availableTo) {
        if (availableFrom.isAfter(availableTo)) {
            throw new ValidationException("Available from date cannot be after available to date");
        }

        if (availableFrom.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Available from date cannot be in the past");
        }
    }

    private FarmHouse convertToEntity(FarmHouseDTO dto) {
        FarmHouse farmHouse = new FarmHouse();
        farmHouse.setName(dto.getName());
        farmHouse.setLocation(dto.getLocation());
        farmHouse.setCapacity(dto.getCapacity());
        farmHouse.setPricePerNight(dto.getPricePerNight());
        farmHouse.setAvailableFrom(dto.getAvailableFrom());
        farmHouse.setAvailableTo(dto.getAvailableTo());
        farmHouse.setIsAvailable(dto.getIsAvailable());
        farmHouse.setContactEmail(dto.getContactEmail());
        farmHouse.setContactPhone(dto.getContactPhone());
        return farmHouse;
    }

    private FarmHouseResponseDTO convertToResponseDTO(FarmHouse farmHouse) {
        FarmHouseResponseDTO responseDTO = new FarmHouseResponseDTO();
        responseDTO.setId(farmHouse.getId());
        responseDTO.setName(farmHouse.getName());
        responseDTO.setLocation(farmHouse.getLocation());
        responseDTO.setCapacity(farmHouse.getCapacity());
        responseDTO.setPricePerNight(farmHouse.getPricePerNight());
        responseDTO.setAvailableFrom(farmHouse.getAvailableFrom());
        responseDTO.setAvailableTo(farmHouse.getAvailableTo());
        responseDTO.setIsAvailable(farmHouse.getIsAvailable());
        responseDTO.setContactEmail(farmHouse.getContactEmail());
        responseDTO.setContactPhone(farmHouse.getContactPhone());
        responseDTO.setCreatedAt(farmHouse.getCreatedAt());
        responseDTO.setUpdatedAt(farmHouse.getUpdatedAt());
        return responseDTO;
    }
}
