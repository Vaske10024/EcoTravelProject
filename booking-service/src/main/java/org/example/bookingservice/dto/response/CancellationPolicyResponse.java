package org.example.bookingservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CancellationPolicyResponse {

    private Long id;
    private String policyName;
    private Integer refundPercentage;
}
