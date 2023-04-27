//package com.seahigh.tutorheroes.oss.controller;
//
//import cn.hutool.core.date.DateUtil;
//import cn.hutool.core.util.IdUtil;
//import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
//import com.seahigh.tutorheroes.oss.VO.OssVO;
//import com.seahigh.tutorheroes.oss.config.OSSConfig;
//import com.seahigh.tutorheroes.oss.constant.OssType;
////import com.seahigh.tutorheroes.oss.utils.MinioTemplate;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.ibatis.annotations.Delete;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.Objects;
//
///**
// * @author wangyonggang
// * @date 2023/4/11
// * @description
// */
//@RestController
//@RequestMapping(value = "/oss")
//@Slf4j
//public class FileUploadController {
//
//    /**
//     * 上传的文件夹(根据时间确定)
//     */
//    public static final String NORM_DAY_PATTERN = "yyyy/MM/dd";
//
//    @Resource
//    private OSSConfig ossConfig;
////    @Resource
////    private MinioTemplate minioTemplate;
//
//    @GetMapping(value = "/upload-url")
//    public ServerResponseEntity<List<OssVO>> info(@RequestParam Integer fileNum) {
//        List<OssVO> res = new ArrayList<>();
//        // minio文件上传
//        if (Objects.equals(ossConfig.getOssType(), OssType.MINIO.value())) {
//            res = _fillMinIoInfo(fileNum);
//        }
//        return ServerResponseEntity.success(res);
//    }
//
//    @DeleteMapping
//    public ServerResponseEntity<String> delete(@RequestParam String filePath) {
//        log.warn(filePath);
//        // 获取文件的实际路径--数据库中保存的文件路径为： / + 实际的文件路径
//        String[] split = filePath.split(",");
//        for (String s : split) {
//            if (s.startsWith("/")) {
//                s = s.substring(1);
//            }
//            try {
//                minioTemplate.removeObject(s);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        return ServerResponseEntity.success("删除成功");
//    }
//
//    private List<OssVO> _fillMinIoInfo(Integer fileNum) {
//        List<OssVO> ossVOList = new ArrayList<>();
//        for (int i = 0; i<fileNum; i++) {
//            OssVO oss = _loadOssVO();
//            String actionUrl = minioTemplate.getPresignedObjectUrl(oss.getDir() + oss.getFileName());
//            oss.setActionUrl(actionUrl);
//            ossVOList.add(oss);
//        }
//        return ossVOList;
//    }
//
//    private OssVO _loadOssVO() {
//        OssVO ossVo = new OssVO();
//        String dir = DateUtil.format(new Date(), NORM_DAY_PATTERN)+ "/";
//        String fileName = IdUtil.simpleUUID();
//        ossVo.setDir(dir);
//        ossVo.setFileName(fileName);
//        return ossVo;
//    }
//
//}
