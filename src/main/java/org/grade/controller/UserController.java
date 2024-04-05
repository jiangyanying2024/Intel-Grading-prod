package org.grade.controller;

import org.grade.model.dto.User.*;
import org.grade.common.Result;
import org.grade.service.IUserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;


@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private IUserService userService;
    @PostMapping("/login")
    public Result login(@RequestBody UserLoginRequest userLoginRequest) {
        return userService.login(userLoginRequest);
    }

    @GetMapping("/profile")
    public Result profile() {
        return userService.profile();
    }
    @GetMapping("/logout")
    public Result logout() {
        return userService.logout();
    }

    @PostMapping("/register")
    public Result register(@RequestPart("file") MultipartFile file,
                           @RequestPart("entity") UserRegisterRequest userRegisterRequest) throws IOException {
        return userService.register(file, userRegisterRequest);
    }
    @PutMapping("/avatar")
    public Result avatar(@RequestPart("file") MultipartFile file){
        return userService.avatar(file);
    }
    @GetMapping("info")
    public Result info() {
        return userService.info();
    }

    @PutMapping("/update")
    public Result update(@RequestBody UserUpdateRequest userUpdateRequest) {
        return userService.update(userUpdateRequest);
    }

    @PostMapping("/forget")
    public Result forget(@RequestBody PasswordForgetRequest passwordForgetRequest) {
        return userService.forget(passwordForgetRequest);
    }

    @PutMapping("/change")
    public Result change(@RequestBody PasswordChangeRequest passwordChangeRequest) {
        return userService
                .change(passwordChangeRequest.getRawPassword(), passwordChangeRequest.getNewPassword());
    }
}
