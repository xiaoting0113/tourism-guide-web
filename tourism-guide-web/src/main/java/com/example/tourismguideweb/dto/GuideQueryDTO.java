package com.example.tourismguideweb.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GuideQueryDTO extends PageQueryDTO {

    private Long destinationId;

    private String tag;

    /** LIKE / VIEW / NEW */
    private String orderBy;
}
