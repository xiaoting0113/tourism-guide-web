package com.example.tourismguideweb.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class DestinationQueryDTO extends PageQueryDTO {

    private String province;

    private String city;

    private Long categoryId;

    private Long themeId;

    private Long seasonId;
}
