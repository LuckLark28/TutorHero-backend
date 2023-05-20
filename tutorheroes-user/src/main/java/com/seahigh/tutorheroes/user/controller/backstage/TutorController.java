package com.seahigh.tutorheroes.user.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorEducationDTO;
import com.seahigh.tutorheroes.user.DTO.tutor.TutorQueryDTO;
import com.seahigh.tutorheroes.user.VO.tutor.TutorVO;
import com.seahigh.tutorheroes.user.service.TutorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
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

    @GetMapping("page")
    public ServerResponseEntity<List<TutorVO>> getTutorInPage(@Valid @RequestBody PageDTO pageDTO, @RequestBody TutorQueryDTO tutorQueryDTO) {
        return tutorService.getTutorsInPage(pageDTO, tutorQueryDTO);
    }

    @PostMapping("/tutor-education-verify")
    public ServerResponseEntity<String> verifyEducation(@RequestBody TutorEducationDTO tutorEducationDTO) {
        if (tutorEducationDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("id 不能为空");
        }
        return tutorService.verifyTutorEducation(tutorEducationDTO.getId());
    }

    @PostMapping("/tutor-education-reject")
    public ServerResponseEntity<String> rejectEducation(@RequestBody TutorEducationDTO tutorEducationDTO) {
        if (tutorEducationDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("id 不能为空");
        }
        return tutorService.rejectTutorEducation(tutorEducationDTO.getId());
    }
}
