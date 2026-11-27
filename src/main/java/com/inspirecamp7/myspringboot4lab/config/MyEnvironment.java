package com.inspirecamp7.myspringboot4lab.config;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Builder
@ToString
public class MyEnvironment {
    String mode;
}
