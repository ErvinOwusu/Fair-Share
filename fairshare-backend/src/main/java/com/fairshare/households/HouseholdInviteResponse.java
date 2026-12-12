package com.fairshare.households;

import java.time.Instant;
import java.util.UUID;

/**
 * Reports an invitation and its acceptance window.
 */
public record HouseholdInviteResponse(
        UUID id, UUID householdId, String email, String code,
        Instant createdAt, Instant expiresAt) {}
