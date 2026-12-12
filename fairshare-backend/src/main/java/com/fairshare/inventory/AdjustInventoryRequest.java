package com.fairshare.inventory;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Changes an item quantity by one unit.
 */
public record AdjustInventoryRequest(@NotNull @Min(-1) @Max(1) Integer delta) {
}
