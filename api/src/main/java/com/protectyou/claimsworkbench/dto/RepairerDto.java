package com.protectyou.claimsworkbench.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairerDto {
    private long id;
    private String name;
    private String email;
    private String phone;
}
