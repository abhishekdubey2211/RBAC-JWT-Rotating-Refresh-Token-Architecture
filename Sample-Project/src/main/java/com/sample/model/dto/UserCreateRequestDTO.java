package com.sample.model.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreateRequestDTO {

    @NotBlank
    @Size(min = 3, max = 30)
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$")
    private String userName;

    @NotBlank
    @Size(min = 2, max = 50)
    private String firstName;

    @Size(max = 50)
    private String middleName;

    @NotBlank
    @Size(min = 2, max = 50)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 100)
    private String emailId;

    @NotBlank
    @Pattern(regexp = "^[6-9][0-9]{9}$")
    private String contactNo;

    @PastOrPresent
    private LocalDate dateOfBirth;

    @Size(max = 500)
    private String profileImage;

    @Size(max = 500)
    private String about;

    // Strong password validation
    @NotBlank
    @Size(min = 8, max = 100)
    @Pattern(
        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$",
        message = "Password must contain upper, lower, digit and special character"
    )
    private String password;

    // Optional address creation
    @Valid
    private List<AddressRequestDTO> addresses;
}