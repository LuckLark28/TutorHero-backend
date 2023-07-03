package com.seahigh.tutorheroes.university.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.university.DTO.UniversityDTO;
import com.seahigh.tutorheroes.university.DTO.UniversityQueryDTO;
import com.seahigh.tutorheroes.university.VO.UniversityVO;
import com.seahigh.tutorheroes.university.service.UniversityService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController("BackstageUniversityController")
public class UniversityController {

    @Resource
    private UniversityService universityService;

    @PostMapping
    public ServerResponseEntity<String> createNewUniversity(@Valid @RequestBody UniversityDTO universityDTO) {
        universityService.createNewUniversity(universityDTO);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<UniversityVO>> getUniversityInPage(@Valid PageDTO pageDTO, UniversityQueryDTO universityQueryDTO) {
        return ServerResponseEntity.success(universityService.getUniversityInPage(pageDTO, universityQueryDTO));
    }

    @PutMapping
    public ServerResponseEntity<String> updateUniversity(@RequestBody UniversityDTO universityDTO) {
        if (universityDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("id不能为空");
        }
        universityService.updateUniversity(universityDTO);
        return ServerResponseEntity.success("OK");
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteUniversity(@RequestParam Long universityId) {
        universityService.deleteUniversity(universityId);
        return ServerResponseEntity.success("OK");
    }

}
