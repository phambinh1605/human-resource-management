package com.rm.work_service.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.rm.work_service.dto.response.IMMByYear;
import com.rm.work_service.utils.format_number.BigDecimalSerializer;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.beans.Transient;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IMMByYearDTO {
    String projectId;
    String projectName;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal janMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal febMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal marMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal aprMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal mayMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal junMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal julMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal augMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal sepMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal octMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal novMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal decMM;

    @JsonSerialize(using = BigDecimalSerializer.class)
    BigDecimal totalMM;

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
