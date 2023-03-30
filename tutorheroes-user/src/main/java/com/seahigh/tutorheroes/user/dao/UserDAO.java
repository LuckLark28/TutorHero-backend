package com.seahigh.tutorheroes.user.dao;

import com.seahigh.tutorheroes.user.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserDAO {
    public int createUser(User user);

    public User getUserByUserUuid(@Param("userUuid") String userUuid);
}
