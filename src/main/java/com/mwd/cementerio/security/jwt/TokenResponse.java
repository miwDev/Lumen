package com.mwd.cementerio.security.jwt;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
public class TokenResponse {
    private final String token;
}
