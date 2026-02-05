package com.spaisingtech.authservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

@AllArgsConstructor
@Getter
public class RefreshToken implements Serializable {
    private String token;
    private String userId;
}

