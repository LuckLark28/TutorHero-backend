package com.seahigh.tutorheroes.remote.business.constant;

/**
 * @author wangyonggang
 * @date 2023/6/14
 * @description
 */
public enum WechatRobotEnum {
    NEW_GOODS_ROBOT("新商品审核通知")
    ;

    private final String name;

    WechatRobotEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
