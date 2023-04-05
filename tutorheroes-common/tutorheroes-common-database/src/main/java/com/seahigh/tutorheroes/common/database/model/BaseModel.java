package com.seahigh.tutorheroes.common.database.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;
import java.util.Date;

/**
 * 阿里java开发手册： 【强制】表必备三字段：id, create_time, update_time。 说明：其中 id 必为主键，类型为 bigint unsigned、单表时自增、步长为
 * 1。create_time, update_time 的类型均为 datetime类型，
 * 前者现在时表示主动式创建，后者过去分词表示被动式更新。
 */
public class BaseModel implements Serializable {

    protected Long id;

    /**
     * 创建时间戳
     */
    @TableField(fill = FieldFill.INSERT)
    protected Long timeCreated;

    /**
     * 更新时间戳
     */
    @TableField(fill = FieldFill.UPDATE)
    protected Long timeUpdated;

    /**
     * 删除时间
     */
    protected Long timeDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTimeCreated() {
        return timeCreated;
    }

    public void setTimeCreated(Long timeCreated) {
        this.timeCreated = timeCreated;
    }

    public Long getTimeUpdated() {
        return timeUpdated;
    }

    public void setTimeUpdated(Long timeUpdated) {
        this.timeUpdated = timeUpdated;
    }

    public Long getTimeDeleted() {
        return timeDeleted;
    }

    public void setTimeDeleted(Long timeDeleted) {
        this.timeDeleted = timeDeleted;
    }

    @Override
    public String toString() {
        return "BaseModel{" +
                "id=" + id +
                ", createTime=" + timeCreated +
                ", updateTime=" + timeUpdated +
                ", timeDeleted=" + timeDeleted +
                '}';
    }
}

