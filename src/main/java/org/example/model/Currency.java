package org.example.model;

import lombok.*;

@Getter
@AllArgsConstructor
public class Currency {

    @Setter
    private Long id;

    private String code;
    private String fullName;
    private String sign;

    public Currency(String code, String fullName, String sign) {
        this(null, code, fullName, sign);
    }
}
