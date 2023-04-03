package com.seahigh.tutorheroes.user.dao;

import com.seahigh.tutorheroes.user.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserDAO {
    int createUser(User user);

    User getUserByUserUuid(@Param("userUuid") String userUuid);

    User getUserByEmail(@Param("email") String email);

    User getUserByPhone(@Param("phone") String phone);
}
