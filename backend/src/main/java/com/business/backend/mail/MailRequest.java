package com.business.backend.mail;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record MailRequest(
        @NotBlank @Email String emailReceiver,
        @NotBlank String subject,
        @NotBlank String body
) {
}
