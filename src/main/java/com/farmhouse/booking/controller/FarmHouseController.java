package com.farmhouse.booking.controller;

import com.farmhouse.booking.dto.FarmHouseDTO;
import com.farmhouse.booking.dto.FarmHouseResponseDTO;
import com.farmhouse.booking.service.FarmHouseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farmhouses")
@CrossOrigin(origins = "*")
public class FarmHouseController {
    private final FarmHouseService farmHouseService;

    @Autowired
    public FarmHouseController(FarmHouseService farmHouseService) {
        this.farmHouseService = farmHouseService;
    }

    @PostMapping
    public ResponseEntity<FarmHouseResponseDTO> createFarmHouse(
            @Valid @RequestBody FarmHouseDTO farmHouseDTO) {

        FarmHouseResponseDTO createdFarmHouse = farmHouseService.createFarmHouse(farmHouseDTO);
        return new ResponseEntity<>(createdFarmHouse, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FarmHouseResponseDTO> getFarmHouseById(@PathVariable Long id) {
        FarmHouseResponseDTO farmHouse = farmHouseService.getFarmHouseById(id);
        return ResponseEntity.ok(farmHouse);
    }

    @GetMapping
    public ResponseEntity<List<FarmHouseResponseDTO>> getAllFarmHouses() {
        List<FarmHouseResponseDTO> allFarmHouses = farmHouseService.getAllFarmHouses();
        return ResponseEntity.ok(allFarmHouses);
    }

    @GetMapping("/search")
    public ResponseEntity<List<FarmHouseResponseDTO>> searchByLocation(@RequestParam String location) {
        return ResponseEntity.ok(farmHouseService.searchByLocation(location));
    }

    @GetMapping("/filter/price")
    public ResponseEntity<List<FarmHouseResponseDTO>> filterByPrice(
            @RequestParam Double minPrice, 
            @RequestParam Double maxPrice) {
        return ResponseEntity.ok(farmHouseService.filterByPriceRange(minPrice, maxPrice));
    }

    @GetMapping("/filter/capacity")
    public ResponseEntity<List<FarmHouseResponseDTO>> filterByCapacity(@RequestParam Integer minCapacity) {
        return ResponseEntity.ok(farmHouseService.filterByCapacity(minCapacity));
    }

    
}

