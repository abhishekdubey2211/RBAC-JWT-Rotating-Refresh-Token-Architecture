package com.sample.model.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressRequestDTO {

    @NotBlank
    private String addressType;

    private String organisationName; // HOME, WORK, BILLING etc.
    
    @NotBlank
    private String address1;

    private String address2;

    private String landmark;

    private String village;
    private String taluka;

    @NotBlank
    private String district;

    @NotNull
    private Long zipcode;

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @NotBlank
    private String country;

    private boolean isPrimary;
    

    private Double longitude;
    private Double latitude;
}