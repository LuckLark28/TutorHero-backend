package com.seahigh.tutorheroes.user.service;

import com.seahigh.tutorheroes.user.model.User;
import org.apache.ibatis.annotations.Param;

public interface UserService {
    String createUser(User user);

    User getUserByUserUuid(@Param("userUuid") String userUuid);
}
