package com.food.dto;

import com.food.entity.User;
import lombok.Data;

/**
 * 登录响应
 */
@Data
public class LoginResponse {

    private String token;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private UserInfo user;

    @Data
    public static class UserInfo {
        private Long id;
        private String username;
        private String nickname;
        private String email;
        private String phone;
        private String avatar;
        private String role;

        public static UserInfo fromUser(User user) {
            UserInfo info = new UserInfo();
            info.setId(user.getId());
            info.setUsername(user.getUsername());
            info.setNickname(user.getNickname());
            info.setEmail(user.getEmail());
            info.setPhone(user.getPhone());
            info.setAvatar(user.getAvatar());
            info.setRole(user.getRole());
            return info;
        }
    }
}
