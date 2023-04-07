package com.seahigh.tutorheroes.tutor.model;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
public class AbilityCode {

    /**
     * 能力占有的位数
     * 由于 java 的 long 仅支持 64 位，所以最多只能支持 64 个能力
     */
    private Integer bit;

    /**
     * 能力会有类别的父子关系
     * 比如 计算机 > 机器学习
     */
    private String name;

    private String description;
}
