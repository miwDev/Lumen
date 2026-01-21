package com.mwd.cementerio.security.jwt;

import lombok.*;

@Getter
@Setter
@RequiredArgsConstructor
public class TokenResponse {
    private final String token;
}
