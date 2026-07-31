package com.example.tourismguideweb.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Data
public class PlanSaveDTO {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotNull(message = "天数不能为空")
    private Integer days;

    private String preferences;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer isPublic;

    private List<PlanDayDTO> dayList;

    @Data
    public static class PlanDayDTO {
        private Integer dayNumber;
        private Long destinationId;
        private Integer sortOrder;
        private String description;
        private String tip;
        private String poiData;
    }
}
