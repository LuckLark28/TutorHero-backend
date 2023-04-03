package com.seahigh.tutorheroes.user.service;

import com.seahigh.tutorheroes.user.model.User;
import org.apache.ibatis.annotations.Param;

public interface UserService {
    User createUser(User user);

    User getUserByUserUuid(@Param("userUuid") String userUuid);

    User getUserByEmail(@Param("email") String email);

    User getUserByPhone(@Param("phone") String phone);
}
