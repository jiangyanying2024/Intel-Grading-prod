package org.grade.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProfileVO {
    private String userName;
    private Integer roleId;
}
