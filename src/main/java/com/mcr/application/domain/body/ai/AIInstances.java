package com.mcr.application.domain.body.ai;

import lombok.Data;

import java.util.List;

@Data
public class AIInstances {
    private List<Double> bbox;
    private Double score;
}
