package com.seahigh.tutorheroes.user.utils;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.user.constants.GenderEnum;
import com.seahigh.tutorheroes.user.model.user.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/12
 * @description
 */
@Component
public class UserBeanUtil {

    public UserPublicVO mapModelToUserPublicVO(User user) {
        UserPublicVO userPublicVO = BeanUtil.copyProperties(user, UserPublicVO.class);
        userPublicVO.setGender(GenderEnum.getByValue(user.getGender()).getName());
        return userPublicVO;
    }

    public List<UserPublicVO> mapModelToUserPublicVO(List<User> users) {
        List<UserPublicVO> list = new ArrayList<>();
        for (User user : users) {
            list.add(mapModelToUserPublicVO(user));
        }
        return list;
    }

    public UserDetailVO mapModelToUserDetailVO(User user) {
        UserDetailVO userDetailVO = BeanUtil.copyProperties(user, UserDetailVO.class);
        userDetailVO.setGender(GenderEnum.getByValue(user.getGender()).getName());
        return userDetailVO;
    }
}
