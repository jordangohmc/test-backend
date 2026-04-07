package com.mcr.application.domain.body.ai;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class AIOutputJson {
    private String imageName;
    private List<AIInstances> instances = new ArrayList<>();
    private Integer numberOfInstances;
}
