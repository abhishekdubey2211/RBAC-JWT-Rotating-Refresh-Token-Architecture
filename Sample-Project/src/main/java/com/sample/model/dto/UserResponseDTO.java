package com.sample.model.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sample.model.entity.Group;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // ⬅️ Ignore null fields
public class UserResponseDTO {

    private String userUniqueId;

    private String userName;

    private String firstName;

    private String middleName;

    private String lastName;

    private String emailId;

    private String contactNo;

    private LocalDate dateOfBirth;

    private String profileImage;

    private String about;

    private Boolean enabled;

    private LocalDateTime createdAt;

    private List<AddressResponseDTO> addresses;
    private Set<Group> groups ;

    }