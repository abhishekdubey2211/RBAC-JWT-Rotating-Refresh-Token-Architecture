package com.sample.model.mapper;

import org.mapstruct.*;
import com.sample.model.dto.*;
import com.sample.model.entity.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    /* ================= USER CREATE ================= */

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userUniqueId", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "addresses", ignore = true) // handled manually
    UserEntity toEntity(UserCreateRequestDTO dto);


    /* ================= USER RESPONSE ================= */

    @Mapping(source = "addresses", target = "addresses")
    UserResponseDTO toResponseDTO(UserEntity entity);


    /* ================= USER UPDATE ================= */

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userUniqueId", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    void updateUserFromDto(UserCreateRequestDTO dto, @MappingTarget UserEntity entity);


    /* ================= ADDRESS MAPPING ================= */

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(source = "primary", target = "isPrimary")
    Address toAddressEntity(AddressRequestDTO dto);

    @Mapping(source = "primary", target = "isPrimary")
    AddressResponseDTO toAddressResponseDTO(Address entity);
}