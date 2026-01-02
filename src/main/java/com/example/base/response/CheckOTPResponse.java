package com.example.base.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CheckOTPResponse {
    private boolean exists;
}

