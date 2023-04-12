package com.seahigh.tutorheroes.university.controller;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.university.DTO.UniversityDTO;
import com.seahigh.tutorheroes.university.DTO.UniversityQueryDTO;
import com.seahigh.tutorheroes.university.VO.UniversityVO;
import com.seahigh.tutorheroes.university.service.UniversityService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/university")
public class UniversityController {
    @Resource
    private UniversityService universityService;

    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("university pong");
    }

    @GetMapping("/basic-info")
    public ServerResponseEntity<UniversityBasicInfoVO> getUniversityBasicInfo(@RequestParam Long universityId) {

        return universityService.getUniversityBasicInfo(universityId);
    }

    @PostMapping
    public ServerResponseEntity<UniversityVO> createNewUniversity(@RequestBody UniversityDTO universityDTO) {

        return universityService.createNewUniversity(universityDTO);
    }

    @GetMapping("/list-basic-info")
    public ServerResponseEntity<List<UniversityBasicInfoVO>> getUniversityBasicInfoByPage(@RequestParam(required = false) String name) {

        return universityService.getUniversityBasicInfoList(name);
    }

    @GetMapping("/list-basic-info-by-ids")
    public ServerResponseEntity<List<UniversityBasicInfoVO>> getUniversityBasicInfoByIds(@RequestParam List<Long> universityIds) {

        return universityService.getUniversityBasicInfoByIds(universityIds);
    }

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<UniversityBasicInfoVO>> getUniversityInPage(PageDTO pageDTO, UniversityQueryDTO universityQueryDTO) {

        return universityService.getUniversityInPage(pageDTO, universityQueryDTO);
    }

    @PutMapping
    public ServerResponseEntity<String> updateUniversity(@RequestBody UniversityDTO universityDTO) {

        return universityService.updateUniversity(universityDTO);
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteUniversity(@RequestParam Long universityId) {

        return universityService.deleteUniversity(universityId);
    }

}
