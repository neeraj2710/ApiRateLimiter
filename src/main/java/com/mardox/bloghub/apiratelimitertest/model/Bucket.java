package com.mardox.bloghub.apiratelimitertest.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Bucket {

    private Integer tokens;
    private Long lastRefillTime;

}
