package org.grade.model.dto.Region;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegionGetNumberRequest {
    private String userId;
    private String paperId;
    private Integer regionNumber;
}
