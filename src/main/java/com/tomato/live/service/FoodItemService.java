
package com.tomato.live.service;

import com.tomato.live.dto.FoodItemRequest;
import com.tomato.live.dto.FoodItemResponse;
import com.tomato.live.entity.FoodItem;
import com.tomato.live.repository.FoodItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoodItemService {

    private final FoodItemRepository foodItemRepository;

    public FoodItemService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    @Transactional
    public FoodItemResponse createFoodItem(FoodItemRequest request) {

        FoodItem foodItem = new FoodItem();

        foodItem.setName(request.getName());
        foodItem.setDescription(request.getDescription());
        foodItem.setPrice(request.getPrice());
        foodItem.setAvailable(true);

        FoodItem savedFoodItem = foodItemRepository.save(foodItem);

        return convertToResponse(savedFoodItem);
    }

    @Transactional(readOnly = true)
    public List<FoodItemResponse> getAvailableFoodItems() {

        return foodItemRepository.findByAvailableTrue()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FoodItemResponse getFoodItemById(Long id) {

        FoodItem foodItem = foodItemRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Food item not found"));

        return convertToResponse(foodItem);
    }

    private FoodItemResponse convertToResponse(FoodItem foodItem) {

        FoodItemResponse response = new FoodItemResponse();

        response.setId(foodItem.getId());
        response.setName(foodItem.getName());
        response.setDescription(foodItem.getDescription());
        response.setPrice(foodItem.getPrice());
        response.setAvailable(foodItem.isAvailable());
        response.setCreatedAt(foodItem.getCreatedAt());

        return response;
    }
}
