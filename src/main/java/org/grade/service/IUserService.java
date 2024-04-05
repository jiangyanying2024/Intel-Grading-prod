package org.grade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.grade.model.dto.User.PasswordForgetRequest;
import org.grade.model.dto.User.UserLoginRequest;
import org.grade.model.dto.User.UserRegisterRequest;
import org.grade.common.Result;
import org.grade.model.dto.User.UserUpdateRequest;
import org.grade.model.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IUserService extends IService<User> {
    Result login(UserLoginRequest userLoginRequest);

    Result logout();

    Result register(MultipartFile file, UserRegisterRequest userRegisterRequest) throws IOException;

    Result info();

    Result update(UserUpdateRequest userUpdateRequest);

    Result change(String rawPassword, String newPassword);

    Result forget(PasswordForgetRequest passwordForgetRequest);

    Result avatar(MultipartFile file);

    Result profile();
}
