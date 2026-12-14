package com.example.inventory_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import com.example.inventory_service.dto.ReserveRequest;
import com.example.inventory_service.exception.OutOfStockException;
import com.example.inventory_service.model.Inventory;
import com.example.inventory_service.repository.InventoryRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {
    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void reservationDoesNotDecrementAnyLineWhenOneLineIsShort() {
        Inventory available = new Inventory(1L, 5);
        Inventory shortStock = new Inventory(2L, 1);
        when(inventoryRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(available));
        when(inventoryRepository.findByProductIdForUpdate(2L)).thenReturn(Optional.of(shortStock));

        assertThrows(OutOfStockException.class, () -> inventoryService.reserve(List.of(
            new ReserveRequest(1L, 2),
            new ReserveRequest(2L, 2)
        )));

        assertEquals(5, available.getAvailable());
        assertEquals(1, shortStock.getAvailable());
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void reservationCombinesRepeatedProductLinesBeforeDecrementingStock() {
        Inventory inventory = new Inventory(1L, 5);
        when(inventoryRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(inventory)).thenReturn(inventory);

        inventoryService.reserve(List.of(
            new ReserveRequest(1L, 2),
            new ReserveRequest(1L, 3)
        ));

        assertEquals(0, inventory.getAvailable());
        verify(inventoryRepository, times(1)).findByProductIdForUpdate(1L);
        verify(inventoryRepository).save(inventory);
    }

    @Test
    void reservationRejectsQuantityTotalsThatOverflow() {
        assertThrows(IllegalArgumentException.class, () -> inventoryService.reserve(List.of(
            new ReserveRequest(1L, Integer.MAX_VALUE),
            new ReserveRequest(1L, 1)
        )));

        verify(inventoryRepository, never()).findByProductIdForUpdate(1L);
        verify(inventoryRepository, never()).save(any());
    }
}
