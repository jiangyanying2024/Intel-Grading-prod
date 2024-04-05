package org.grade.pattern;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.grade.mapper.UserMapper;
import org.grade.model.dto.User.UserRegisterRequest;
import org.grade.model.entity.Student;
import org.grade.model.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

@Component
public class StudentRegister extends UserRegisterTemplate{
    @Resource
    private UserMapper userMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 清除查询手机号判断
     */
    public boolean isExistPhone(UserRegisterRequest request) {
        return false;
    }
    public void saveUser(UserRegisterRequest request, String avatarUrl) {
        // 1.获取request中的student和user对象
        Student student = request.getStudent();
        User user = request.getUser();

        // 2.密码加密
        user.setUserPassword(passwordEncoder
                .encode(user.getUserPassword()));
        // 3.设置头像路径
        user.setUserImage(avatarUrl);
        // 4.user存入数据库
        if(userMapper.insert(user) < 0) {
            throw new RuntimeException("用户注册失败");
        }
        // 5.获取userId，和学号
        String userId = user.getUserId();
        String studentNumber = student.getStudentNumber();
        // 6.将相关信息存入数据库
        userMapper.register(user.getUserId(), request.getRoleId());
        userMapper.registerStudent(userId, studentNumber);
    }
}
