package com.rm.work_service.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.rm.work_service.dto.response.IMMByYear;
import com.rm.work_service.utils.format_number.BigDecimalSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IMMByYearDTO {
    private String projectId;
    private String projectName;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal janMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal febMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal marMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal aprMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal mayMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal junMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal julMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal augMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal sepMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal octMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal novMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal decMM;


    public IMMByYearDTO(IMMByYear response) {
        this.projectId = response.getProjectId();
        this.projectName = response.getProjectName();
        this.janMM = response.getJanMM();
        this.febMM = response.getFebMM();
        this.marMM = response.getMarMM();
        this.aprMM = response.getAprMM();
        this.mayMM = response.getMayMM();
        this.junMM = response.getJunMM();
        this.julMM = response.getJulMM();
        this.augMM = response.getAugMM();
        this.sepMM = response.getSepMM();
        this.octMM = response.getOctMM();
        this.novMM = response.getNovMM();
        this.decMM = response.getDecMM();
    }
}
