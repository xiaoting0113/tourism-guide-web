package com.example.tourismguideweb.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PlanGenerateDTO {

    @NotNull(message = "请选择行程起点景点")
    private Long anchorDestinationId;
}
