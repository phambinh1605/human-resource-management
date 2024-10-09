package com.rm.work_service.dto.response;

import java.math.BigDecimal;

public interface IMMByYear {
    String getProjectId();
    String getProjectName();
    BigDecimal getJanMM();
    BigDecimal getFebMM();
    BigDecimal getMarMM();
    BigDecimal getAprMM();
    BigDecimal getMayMM();
    BigDecimal getJunMM();
    BigDecimal getJulMM();
    BigDecimal getAugMM();
    BigDecimal getSepMM();
    BigDecimal getOctMM();
    BigDecimal getNovMM();
    BigDecimal getDecMM();
}
