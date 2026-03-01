package com.sample.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // ⬅️ Ignore null fields
public class AddressResponseDTO {

    private String addressType;
    private String organisationName; // HOME, WORK, BILLING etc.
    private String address1;
    private String address2;
    private String landmark;
    private String village;
    private String taluka;
    private String district;
    private Long zipcode;
    private String city;
    private String state;
    private String country;
    private boolean isPrimary;
    private Double longitude;
    private Double latitude;
}