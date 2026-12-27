
package com.tomato.live.controller;

import com.tomato.live.dto.FoodItemRequest;
import com.tomato.live.dto.FoodItemResponse;
import com.tomato.live.service.FoodItemService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food-items")
public class FoodItemController {

    private final FoodItemService foodItemService;

    public FoodItemController(FoodItemService foodItemService) {
        this.foodItemService = foodItemService;
    }

    // Create a new food item
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodItemResponse createFoodItem(
            @Valid @RequestBody FoodItemRequest request) {

        return foodItemService.createFoodItem(request);
    }

    // Get all available food items
    @GetMapping
    public List<FoodItemResponse> getAvailableFoodItems() {

        return foodItemService.getAvailableFoodItems();
    }

    // Get food item by ID
    @GetMapping("/{id}")
    public FoodItemResponse getFoodItemById(@PathVariable Long id) {

        return foodItemService.getFoodItemById(id);
    }
}
