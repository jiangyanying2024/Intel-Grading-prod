package org.grade.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentVO {
    private String userId;
    private String userName;
}
