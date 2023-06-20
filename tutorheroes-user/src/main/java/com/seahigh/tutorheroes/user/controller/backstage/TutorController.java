package com.seahigh.tutorheroes.user.controller.backstage;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.user.service.tutor.TutorEducationService;
import com.seahigh.tutorheroes.user.service.tutor.TutorService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController("backstageTutorController")
public class TutorController {
    @Resource
    private TutorService tutorService;
    @Resource
    private TutorEducationService tutorEducationService;

//    @GetMapping("page")
//    public ServerResponseEntity<List<TutorVO>> getTutorInPage(@Valid @RequestBody PageDTO pageDTO, @RequestBody TutorQueryDTO tutorQueryDTO) {
//        return tutorService.(pageDTO, tutorQueryDTO);
//    }

    @PutMapping("/tutor-education-verify")
    public ServerResponseEntity<String> verifyEducation(@RequestParam Long id) {
        return tutorEducationService.verifyTutorEducation(id);
    }

    @PutMapping("/tutor-education-reject")
    public ServerResponseEntity<String> rejectEducation(@RequestParam Long id) {
        return tutorEducationService.rejectTutorEducation(id);
    }

    @GetMapping("/unverified-tutor-education")
    public ServerResponseEntity<List<TutorEducationVO>> getUnverifiedTutorEducation() {
        return tutorEducationService.getUnverifiedTutorEducation();
    }
}
