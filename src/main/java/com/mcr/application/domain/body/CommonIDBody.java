package com.mcr.application.domain.body;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(title = "ID Body")
@Data
public class CommonIDBody {
    @NotNull(message = "id.not.null")
    private Long id;
}
