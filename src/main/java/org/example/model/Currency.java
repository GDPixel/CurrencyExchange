package org.example.model;

import lombok.*;

@Getter
@AllArgsConstructor
public class Currency {

    @Setter
    private Long id;

    private final String code;
    private final String fullName;
    private final String sign;

    public Currency(String code, String fullName, String sign) {
        this(null, code, fullName, sign);
    }
}
