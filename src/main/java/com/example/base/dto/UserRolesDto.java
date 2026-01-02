package com.example.base.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
public class UserRolesDto {
    Integer userId;
    Set<String> roleNames;

    public UserRolesDto(Integer userId,  Set<String> roleNames) {
        this.userId = userId;
        this.roleNames = roleNames;
    }
}

