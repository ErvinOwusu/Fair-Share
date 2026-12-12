package com.fairshare.households;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Describes a household and its membership.
 */
public record HouseholdResponse(
        UUID id,
        String name,
        UUID ownerUserId,
        List<UUID> memberUserIds,
        Instant createdAt) {
}
