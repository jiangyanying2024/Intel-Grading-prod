package org.grade.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TaskVO {
    private String taskId;
    private String userName;
    private String userPhone;
    private String taskName;
    private Integer regionNumber;
    private Integer taskNum;
    private Integer completedNum;
}
