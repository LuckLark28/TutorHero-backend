package com.seahigh.tutorheroes.user.service.tutor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.utils.CompareUtils;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.payment.DTO.coupon.CouponUserMapDTO;
import com.seahigh.tutorheroes.remote.payment.constant.CouponTypeEnum;
import com.seahigh.tutorheroes.remote.payment.feign.CouponFeignClient;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorDTO;
import com.seahigh.tutorheroes.user.access.tutor.*;
import com.seahigh.tutorheroes.user.access.user.UserAccess;
import com.seahigh.tutorheroes.user.model.tutor.Tutor;
import com.seahigh.tutorheroes.user.model.tutor.TutorAbilityMap;
import com.seahigh.tutorheroes.user.model.tutor.TutorEducation;
import com.seahigh.tutorheroes.user.model.user.TutorInvitationLog;
import com.seahigh.tutorheroes.user.model.user.User;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Service
@Slf4j
public class TutorService {
    @Resource
    private TutorAccess tutorAccess;
    @Resource
    private TutorEducationAccess tutorEducationAccess;
    @Resource
    private UserAccess userAccess;
    @Resource
    private TutorAbilityMapAccess tutorAbilityMapAccess;
    @Resource
    private CourseCategoryFeignClient courseCategoryFeignClient;
    @Resource
    private TutorStatisticsAccess tutorStatisticsAccess;
    @Resource
    private TutorInvitationLogAccess tutorInvitationLogAccess;
    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;
    @Resource
    private CouponFeignClient couponFeignClient;

    /**
     * 成为导师第一步，完善个人的 profile
     *
     * @param tutorDTO, 传参没有 name, name 会在第二步中拿到
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveProfile(TutorDTO tutorDTO) {
        log.info("TutorService#saveProfile, tutorDTO: {}", tutorDTO);
        Long userId = AuthUserContext.get().getId();
        Tutor tutor = new Tutor();
        tutor.setBiography(tutorDTO.getBiography());
        tutor.setLanguages(String.join(",", tutorDTO.getLanguages()));
        tutor.setId(userId);

        Tutor savedTutor = tutorAccess.retrieveTutorById(userId);
        if (savedTutor == null) {
            log.info("TutorService#saveProfile, tutor is null, insert tutor");
            tutorAccess.insertTutor(tutor);
            // 更新 user 的 isTutor 字段
            User user = BeanUtil.copyProperties(tutorDTO, User.class);
            user.setId(userId);
            userAccess.updateUserById(user);
        } else {
            List<String> differentFields = CompareUtils.checkFieldsEqual(savedTutor, tutor, "biography", "languages");
            if (differentFields.size() > 0) {
                log.info("TutorService#saveProfile, tutor is not null, update tutor");
                tutorAccess.updateTutorById(tutor);
            }
            User savedUser = userAccess.retrieveUserById(userId);
            if (CompareUtils.checkFieldsEqual(savedUser, tutorDTO, "nickname", "avatar").size() > 0) {
                log.info("TutorService#saveProfile, tutor is not null, update user");
                User user = BeanUtil.copyProperties(tutorDTO, User.class);
                user.setId(userId);
                userAccess.updateUserById(user);
            }
        }
    }

    /**
     * 成为导师第二步，完善个人的学历背景
     */
    @GlobalTransactional
    public void saveTutorNameAndAbilities(TutorDTO tutorDTO) {
        log.info("TutorService#saveTutorNameAndAbilities, tutorDTO: {}", tutorDTO);
        if (tutorDTO.getName().trim().isEmpty()) {
            throw new TutorHeroesException("姓名不能为空");
        }
        Long tutorId = AuthUserContext.get().getId();
        Tutor savedTutor = tutorAccess.retrieveTutorById(tutorId);
        if (!savedTutor.getName().equals(tutorDTO.getName())) {
            log.info("姓名发生变化，需要修改");
            Tutor tutor = new Tutor();
            tutor.setId(tutorId);
            tutor.setName(tutorDTO.getName());
            tutorAccess.updateTutorById(tutor);
            User user = new User();
            user.setId(tutorId);
            user.setName(tutorDTO.getName());
            userAccess.updateUserById(user);
        }

        // tutor 的擅长的课程类别的处理
        List<TutorAbilityMap> tutorAbilityMaps = tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(tutorId);
        List<Long> tutorAbilityMapIds = tutorAbilityMaps.stream().map(TutorAbilityMap::getId).collect(Collectors.toList());
        List<Long> toDeleteTutorAbilityMapIds = tutorAbilityMapIds.stream().filter(e -> !tutorDTO.getAbilities().contains(e)).collect(Collectors.toList());
        List<Long> toAddTutorAbilityMapIds = tutorDTO.getAbilities().stream().filter(e -> !tutorAbilityMapIds.contains(e)).collect(Collectors.toList());

        if (toDeleteTutorAbilityMapIds.size() > 0) {
            log.info("删除的擅长课程类别: {}", toDeleteTutorAbilityMapIds);
            tutorAbilityMapAccess.deleteTutorAbilityMapByIds(toDeleteTutorAbilityMapIds);
            // 如果用户修改了自己的能力，那么之前发布的商品应该下架
            serviceGoodsFeignClient.pauseServiceGoods(tutorId, toDeleteTutorAbilityMapIds);
        }
        if (toAddTutorAbilityMapIds.size() > 0) {
            log.info("新增的擅长课程类别: {}", toAddTutorAbilityMapIds);
            tutorAbilityMapAccess.insertAbilityById(tutorId, toAddTutorAbilityMapIds);
        }
    }

    /**
     * 成为 导师 第三步，完成tutor的注册
     */
    @Transactional(rollbackFor = Exception.class)
    public void becomeTutorFinish() {
        Long userId = AuthUserContext.get().getId();
        User user = userAccess.retrieveUserById(userId);
        if (user.getIsTutor()) {
            return;
        }
        Tutor tutor = tutorAccess.retrieveTutorById(userId);

        if (StrUtil.isBlank(user.getNickname()) || StrUtil.isBlank(tutor.getBiography()) || StrUtil.isBlank(tutor.getName()) || StrUtil.isBlank(tutor.getLanguages())) {
            throw new TutorHeroesException("请先完善个人信息");
        }

        List<TutorEducation> tutorEducations = tutorEducationAccess.retrieveTutorEducationByUserId(userId);
        if (tutorEducations.size() == 0) {
            throw new TutorHeroesException("请先完善个人学历信息");
        }

        List<TutorAbilityMap> tutorAbilityMaps = tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(userId);
        if (tutorAbilityMaps.size() == 0) {
            throw new TutorHeroesException("请先完善个人擅长的专业信息");
        }

        log.info("TutorService#becomeTutorFinish, userId: {}", userId);
        user.setIsTutor(true);
        userAccess.updateUserById(user);
        // 新建 tutor 的统计信息
        tutorStatisticsAccess.createNew(userId);
    }

    public Tutor getTutor(Long tutorId) {
        return tutorAccess.retrieveTutorById(tutorId);
    }

    public List<Tutor> getTutors(List<Long> tutorIds) {
        return tutorAccess.retrieveTutorsByIds(tutorIds);
    }

    /**
     * 拿到导师的擅长的专业类别
     * @param tutorId: 导师的id
     */
    public List<CourseCategoryVO> getCourseCategory(Long tutorId) {
        List<TutorAbilityMap> tutorAbilityMaps = tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(tutorId);
        if (tutorAbilityMaps.size() == 0) {
            return Collections.emptyList();
        }
        List<Long> abilityIds = tutorAbilityMaps.stream().map(TutorAbilityMap::getCourseCategoryId).collect(Collectors.toList());
        return courseCategoryFeignClient.getCourseCategoriesByIds(abilityIds).getData();
    }

    /**
     * 拿到 tutor 的真实姓名
     * @param tutorId tutor 的 id
     * @return tutor 的真实姓名
     */
    public String getTutorName(Long tutorId) {
        log.info("TutorService # getTutorName tutorId: {}", tutorId);
        Tutor tutor = tutorAccess.retrieveTutorById(tutorId);
        if (tutor == null) {
            throw new TutorHeroesException("tutor 不存在");
        } else if (!tutor.getId().equals(AuthUserContext.get().getId())) {
            throw new TutorHeroesException("你没有权限");
        }
        return tutor.getName();
    }

    public void getInvited(Long inviterId, Long inviteeId) {
        if (inviteeId < inviterId) {
            throw new TutorHeroesException("邀请失败，该用户注册比你早～");
        }

        Tutor inviter = tutorAccess.retrieveTutorById(inviterId);
        log.info("TutorService # getInvited inviter: {}", inviter);
        if (inviter == null) {
            throw new TutorHeroesException("邀请码无效，对方不是 tutor");
        }

        TutorInvitationLog tutorInvitationLog = tutorInvitationLogAccess.retrieveById(inviteeId);
        if (tutorInvitationLog != null) {
            throw new TutorHeroesException("你已经被邀请过了，快去邀请别人吧～");
        }

        TutorInvitationLog tutorInvitationLogToSave = new TutorInvitationLog();
        tutorInvitationLogToSave.setId(inviteeId);
        tutorInvitationLogToSave.setInviterId(inviterId);
        tutorInvitationLogAccess.create(tutorInvitationLogToSave);

        CouponUserMapDTO couponUserMapDTO = new CouponUserMapDTO();
        couponUserMapDTO.setCouponId(1676571372676534274L);
        couponUserMapDTO.setCouponType(CouponTypeEnum.TUTOR_BONUS.getValue());
        couponUserMapDTO.setUserId(inviterId);
        couponUserMapDTO.setTimeExpired(TimeUtils.now() +  + 30 * 86400);
        couponFeignClient.giveCouponToUser(couponUserMapDTO);
        couponUserMapDTO.setUserId(inviteeId);
        couponFeignClient.giveCouponToUser(couponUserMapDTO);
    }

    public Integer getInviteCount(Long userId) {
        return tutorInvitationLogAccess.countInviteeByInviterId(userId);
    }

    public List<Long> getTutorAbilityIds(Long tutorId) {
        return tutorAbilityMapAccess.retrieveTutorAbilityMapByTutorId(tutorId).stream().map(TutorAbilityMap::getCourseCategoryId).collect(Collectors.toList());
    }

    public Map<Long, String> getTutorNames(List<Long> tutorIds) {
        List<Tutor> tutors = tutorAccess.retrieveTutorsByIds(tutorIds);
        return tutors.stream().collect(Collectors.toMap(Tutor::getId, Tutor::getName));
    }
}