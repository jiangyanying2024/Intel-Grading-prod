package org.grade.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TeacherVO {
    private String userId;
    private String userImage;
    private String userName;

}
