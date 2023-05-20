package com.seahigh.tutorheroes.user.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorEducationVO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.service.TutorService;
import com.seahigh.tutorheroes.user.utils.Util;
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

    @PostMapping("/save-profile")
    public ServerResponseEntity<TutorVO> saveProfile(@Valid @RequestBody TutorDTO tutorDTO) {
        return tutorService.saveProfile(tutorDTO);
    }

    @GetMapping
    public ServerResponseEntity<TutorVO> getTutorProfile(@RequestParam(required = false) Long tutorId) {
        return tutorService.getTutorProfile(Util._userId(tutorId));
    }

    @PostMapping("/save-tutor-name-and-abilities")
    public ServerResponseEntity<TutorVO> becomeTutorStepTwo(@RequestBody TutorDTO tutorDTO) {
        if (tutorDTO.getName() == null) {
            return ServerResponseEntity.showFailMsg("name 不能为空");
        }
        if (tutorDTO.getAbilities() == null || tutorDTO.getAbilities().isEmpty()) {
            return ServerResponseEntity.showFailMsg("abilities 不能为空");
        }
        return tutorService.saveTutorNameAndAbilities(tutorDTO);
    }

    @PostMapping("/become-tutor-finish")
    public ServerResponseEntity<String> becomeTutorFinish() {
        return tutorService.becomeTutorFinish();
    }

    @PostMapping("/tutor-education")
    public ServerResponseEntity<TutorEducationVO> saveEducation(@Valid @RequestBody TutorEducationDTO tutorEducationDTO) {
        return tutorService.saveTutorEducation(tutorEducationDTO);
    }

    @DeleteMapping("/tutor-education")
    public ServerResponseEntity<String> deleteEducation(@RequestParam Long tutorEducationId) {
        return tutorService.deleteTutorEducation(tutorEducationId);
    }

    @GetMapping("/tutor-education-by-user")
    public ServerResponseEntity<List<TutorEducationVO>> getEducation(@RequestParam(required = false) Long tutorId) {
        return tutorService.getTutorEducationByTutorId(Util._userId(tutorId));
    }

    @GetMapping("/tutor-highest-education")
    public ServerResponseEntity<TutorEducationVO> getHighestEducation(@RequestParam(required = false) Long tutorId) {
        return tutorService.getTutorHighestEducationByTutorId(Util._userId(tutorId));
    }

    @GetMapping("/tutor-name")
    public ServerResponseEntity<String> getTutorName() {
        return tutorService.getTutorName(AuthUserContext.get().getId());
    }

    @GetMapping("/abilities")
    public ServerResponseEntity<List<CourseCategoryVO>> getTutorAbilities() {
        return tutorService.getCourseCategoryByTutorId(AuthUserContext.get().getId());
    }
}
