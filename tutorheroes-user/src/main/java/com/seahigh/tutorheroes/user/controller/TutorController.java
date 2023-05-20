package com.seahigh.tutorheroes.user.controller;

import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorQueryDTO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorEducationVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.service.TutorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@RestController
@RequestMapping("/tutor")
@Slf4j
public class TutorController {

    @Resource
    private TutorService tutorService;

    @GetMapping("page")
    public ServerResponseEntity<List<TutorVO>> getTutorInPage(PageDTO pageDTO, TutorQueryDTO tutorQueryDTO) {
        return tutorService.getTutorsInPage(pageDTO, tutorQueryDTO);
    }

    @PostMapping("/save-profile")
    public ServerResponseEntity<TutorVO> saveProfile(@RequestBody TutorDTO tutorDTO) {
        return tutorService.saveProfile(tutorDTO);
    }

    @GetMapping
    public ServerResponseEntity<TutorVO> getTutorProfile(@RequestParam(required = false) Long tutorId) {
        if (tutorId == null) {
            tutorId = AuthUserContext.get().getId();
        }
        return tutorService.getTutorProfile(tutorId);
    }

    @GetMapping("/basic-info")
    public ServerResponseEntity<TutorBasicInfoVO> getTutorBasicInfo(@RequestParam Long tutorId) {
        return tutorService.getTutorBasicInfo(tutorId);
    }

    @GetMapping("/basic-info-list-by-ids")
    public ServerResponseEntity<List<TutorBasicInfoVO>> getTutorBasicInfosById(@RequestParam List<Long> tutorIds) {
        return tutorService.getTutorBasicInfosById(tutorIds);
    }


    @PostMapping("/save-tutor-name-and-abilities")
    public ServerResponseEntity<TutorVO> becomeTutorStepTwo(@RequestBody TutorDTO tutorDTO) {
        return tutorService.saveTutorNameAndAbilities(tutorDTO);
    }

    @PostMapping("/become-tutor-finish")
    public ServerResponseEntity<String> becomeTutorFinish() {
        return tutorService.becomeTutorFinish();
    }

    @PostMapping("/tutor-education")
    public ServerResponseEntity<TutorEducationVO> saveEducation(@RequestBody TutorEducationDTO tutorEducationDTO) {
        return tutorService.saveTutorEducation(tutorEducationDTO);
    }

    @DeleteMapping("/tutor-education")
    public ServerResponseEntity<String> deleteEducation(@RequestParam Long tutorEducationId) {
        return tutorService.deleteTutorEducation(tutorEducationId);
    }

    @PostMapping("/tutor-education-verify")
    public ServerResponseEntity<String> verifyEducation(@RequestBody TutorEducationDTO tutorEducationDTO) {
        return tutorService.verifyTutorEducation(tutorEducationDTO.getId());
    }

    @PostMapping("/tutor-education-reject")
    public ServerResponseEntity<String> rejectEducation(@RequestBody TutorEducationDTO tutorEducationDTO) {
        return tutorService.rejectTutorEducation(tutorEducationDTO.getId());
    }

    @GetMapping("/tutor-education-by-user")
    public ServerResponseEntity<List<TutorEducationVO>> getEducation(@RequestParam(required = false) Long tutorId) {
        if (tutorId == null) {
            tutorId = AuthUserContext.forceGet().getId();
        }
        return tutorService.getTutorEducationByTutorId(tutorId);
    }

    @GetMapping("/tutor-highest-education")
    public ServerResponseEntity<TutorEducationVO> getHighestEducation(@RequestParam(required = false) Long tutorId) {
        if (tutorId == null) {
            tutorId = AuthUserContext.forceGet().getId();
        }
        return tutorService.getTutorHighestEducationByTutorId(tutorId);
    }

    @GetMapping("/tutor-name")
    public ServerResponseEntity<String> getTutorName(@RequestParam(required = false) Long tutorId) {
        if (tutorId != null && !Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value())) {
            return ServerResponseEntity.showFailMsg("非法操作");
        } else if (tutorId == null) {
            tutorId = AuthUserContext.get().getId();
        }
        return tutorService.getTutorName(tutorId);
    }

    @GetMapping("/abilities")
    public ServerResponseEntity<List<CourseCategoryVO>> getTutorAbilities(@RequestParam(required = false) Long tutorId) {
        if(tutorId == null)
            tutorId = AuthUserContext.get().getId();
        return tutorService.getCourseCategoryByTutorId(tutorId);
    }

}
