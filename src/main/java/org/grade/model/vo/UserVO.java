package org.grade.model.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 对用户数据脱敏
 */
@Data
@Builder
public class UserVO {
    private String userName;
    private Integer userSex;
    private String userPhone;
    private String userEmail;
    private String userSchool;
    private String userImage;
}
