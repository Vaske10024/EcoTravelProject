package org.example.bookingservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GuestResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
}
