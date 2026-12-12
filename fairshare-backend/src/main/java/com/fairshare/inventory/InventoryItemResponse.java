package com.fairshare.inventory;

import java.time.Instant;
import java.util.UUID;

/**
 * Reports the current state of an inventory item.
 */
public record InventoryItemResponse(
        UUID id,
        String name,
        String category,
        String icon,
        int quantity,
        Instant updatedAt) {
}
