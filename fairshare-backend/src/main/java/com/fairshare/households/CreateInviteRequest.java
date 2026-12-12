package com.fairshare.households;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;

/**
 * Identifies the email address to invite.
 */
public record CreateInviteRequest(@NotBlank @Email @Size(max =
        254) String email) {
    public CreateInviteRequest {
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}
