package com.teknopar.teknoparcase.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfessionResponse {
    private UUID id;
    private String name;
    private Set<UserSummary> users;
}

