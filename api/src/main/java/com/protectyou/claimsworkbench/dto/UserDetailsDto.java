package com.protectyou.claimsworkbench.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsDto {
    private long id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
}
