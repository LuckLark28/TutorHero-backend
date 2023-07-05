package com.seahigh.tutorheroes.user.controller.web;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.service.tutor.TutorEducationService;
import com.seahigh.tutorheroes.user.service.tutor.TutorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@RestController("webTutorController")
@RequestMapping("/tutor")
@Slf4j
public class TutorController {
    @Resource
    private TutorService tutorService;
    @Resource
    private TutorEducationService tutorEducationService;

    @PostMapping("/save-profile")
    public ServerResponseEntity<String> saveProfile(@Valid @RequestBody TutorDTO tutorDTO) {
        tutorService.saveProfile(tutorDTO);
        return ServerResponseEntity.success("OK");
    }

    @PostMapping("/save-tutor-name-and-abilities")
    public ServerResponseEntity<String> becomeTutorStepTwo(@RequestBody TutorDTO tutorDTO) {
        if (tutorDTO.getName() == null) {
            return ServerResponseEntity.showFailMsg("name 不能为空");
        }
        if (tutorDTO.getAbilities() == null || tutorDTO.getAbilities().isEmpty()) {
            return ServerResponseEntity.showFailMsg("abilities 不能为空");
        }
        tutorService.saveTutorNameAndAbilities(tutorDTO);
        return ServerResponseEntity.success("OK");
    }

    @PostMapping("/become-tutor-finish")
    public ServerResponseEntity<String> becomeTutorFinish() {
        tutorService.becomeTutorFinish();
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/self-tutor-education")
    public ServerResponseEntity<List<TutorEducationVO>> getTutorEducation() {
        return tutorEducationService.getTutorEducation(AuthUserContext.get().getId(), true);
    }

    @GetMapping("/tutor-name")
    public ServerResponseEntity<String> getTutorName() {
        return ServerResponseEntity.success(tutorService.getTutorName(AuthUserContext.get().getId()));
    }

    @PostMapping("/tutor-education")
    public ServerResponseEntity<TutorEducationVO> saveEducation(@Valid @RequestBody TutorEducationDTO tutorEducationDTO) {
        return tutorEducationService.saveTutorEducation(tutorEducationDTO);
    }

    @DeleteMapping("/tutor-education")
    public ServerResponseEntity<String> deleteEducation(@RequestParam Long tutorEducationId) {
        return tutorEducationService.deleteTutorEducation(tutorEducationId);
    }

    @PutMapping("/invite")
    public ServerResponseEntity<String> getInvited(@RequestParam String invitationCode) {
        long inviterId = Long.parseLong(invitationCode, 0, invitationCode.length(), 36);
        Long inviteeId = AuthUserContext.get().getId();

        if (inviterId == inviteeId) {
            throw new TutorHeroesException("不能邀请自己");
        }
        tutorService.getInvited(inviterId, inviteeId);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/invite-count")
    public ServerResponseEntity<Integer> getInviteCount() {
        return ServerResponseEntity.success(tutorService.getInviteCount(AuthUserContext.get().getId()));
    }

    @GetMapping("/tutor-abilities")
    public ServerResponseEntity<List<CourseCategoryVO>> getTutorAbilities() {
        return ServerResponseEntity.success(tutorService.getCourseCategory(AuthUserContext.get().getId()));
    }
}
