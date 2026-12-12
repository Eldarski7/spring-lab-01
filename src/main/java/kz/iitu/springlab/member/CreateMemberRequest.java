package kz.iitu.springlab.member;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateMemberRequest(
        @NotBlank @Size(max = 100) String name,
        LocalDate membershipExpires) {
}
