package com.rm.work_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkingLogDTO {
    String id;

    @NotNull
    String objectId;

    @NotNull
    String objectName;

    String statusOld;

    String statusNew;

    String workHourOld;

    String workHourNew;

    String descriptionOld;

    String descriptionNew;

    String note;
}
