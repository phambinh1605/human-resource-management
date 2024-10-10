package com.rm.work_service.dto.response;

import com.rm.work_service.dto.IMMByYearDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MMYearFinalResponse {
    List<IMMByYearDTO> mmByYearDTOList;
    Map<String, String> totalMMByMonth;
}
