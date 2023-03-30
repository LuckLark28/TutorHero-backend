package com.seahigh.tutorheroes.knowledgebase.model;

import com.seahigh.tutorheroes.common.model.BaseModel;

// TODO 需要再看
public class Document extends BaseModel {

    /**
     * 文件uuid
     */
    private String documentUuid;

    /**
     * 文件的标题
     */
    private String name;

    /**
     * 文档的描述
     */
    private String description;

    /**
     * 属于哪个表下面的资源
     */
    private String belongToTable;

    /**
     * 属于该表的哪一条数据
     */
    private String belongToUuid;

    /**
     * 文档的链接
     */
    private String url;

    /**
     * 文档的状态
     */
    private Integer status;

    /**
     * 文档的审核人
     */
    private String auditor;

    /**
     * 文档的审核时间
     */
    private Long auditTime;


}
