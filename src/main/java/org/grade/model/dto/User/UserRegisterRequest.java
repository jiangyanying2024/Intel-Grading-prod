package org.grade.model.dto.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.grade.model.entity.Student;
import org.grade.model.entity.User;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterRequest {
    private User user;
    private String roleId;
    private TeacherDTO teacher;
    private Student student;
}
