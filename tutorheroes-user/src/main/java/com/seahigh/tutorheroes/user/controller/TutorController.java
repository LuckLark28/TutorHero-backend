package com.seahigh.tutorheroes.user.controller;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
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

    @PostMapping("/become-tutor-step-one")
    public ServerResponseEntity<TutorVO> becomeTutorStepOne(@RequestBody TutorDTO tutorDTO) {
        return tutorService.becomeTutorStepOne(tutorDTO);
    }

    @PostMapping("/become-tutor-step-two")
    public ServerResponseEntity<TutorVO> becomeTutorStepTwo(@RequestBody TutorDTO tutorDTO) {
        return tutorService.becomeTutorStepTwo(tutorDTO);
    }

    @PostMapping("/become-tutor-step-three")
    public ServerResponseEntity<String> becomeTutorStepThree() {
        return tutorService.becomeTutorStepThree();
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
    public ServerResponseEntity<List<TutorEducationVO>> getEducation(@RequestParam(required = false) Long userId) {
        if (userId == null) {
            userId = AuthUserContext.forceGet().getId();
        }
        return tutorService.getTutorEducationByUserId(userId);
    }
}
