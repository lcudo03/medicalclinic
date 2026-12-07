package com.lcudo03.medicalclinic.mapper;

import com.lcudo03.medicalclinic.dto.CreateUserDTO;
import com.lcudo03.medicalclinic.dto.UpdateUserDTO;
import com.lcudo03.medicalclinic.dto.UserDTO;
import com.lcudo03.medicalclinic.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDTO(User user);

    @Mapping(target = "id", ignore = true)
    User toUser(CreateUserDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "password", ignore = true)
    void updateUser(UpdateUserDTO dto, @MappingTarget User user);
}
