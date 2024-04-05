package org.grade.model.dto.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordForgetRequest {
    private String userPhone;
    private String userEmail;
    private String userPassword;
}
