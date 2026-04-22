package org.example.bookingservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GuestRequest {

    @Schema(example = "Marko")
    @NotBlank(message = "Ime gosta je obavezno.")
    @Size(max = 100)
    private String firstName;

    @Schema(example = "Markovic")
    @NotBlank(message = "Prezime gosta je obavezno.")
    @Size(max = 100)
    private String lastName;

    @Schema(example = "marko.markovic@gmail.com")
    @Email(message = "Email nije validan.")
    @NotBlank(message = "Email je obavezan.")
    @Size(max = 150)
    private String email;

    @Schema(example = "+381641234567")
    @NotBlank(message = "Broj telefona je obavezan.")
    @Pattern(
            regexp = "^[0-9+()\\-\\s]{6,30}$",
            message = "Broj telefona mora imati izmedju 6 i 30 karaktera i moze sadrzati cifre, razmake i +()-."
    )
    private String phoneNumber;
}
