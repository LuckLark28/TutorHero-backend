package com.seahigh.tutorheroes.service.constant;

/**
 * @author wangyonggang
 * @date 2023/4/20
 * @description
 */
public class UserModifiableFieldsConstant {
    public final String[] serviceGoodsModifiableFields = {"title", "description", "courseCategoryId", "images", "video", "searchTags", "businessType"};

    public final String[] servicePricePackageModifiableFields = {"name", "detail", "deliveryTime", "price"};

    public final String[] applicationServicePriceExtraFields = {"personalStatementCount", "resumeCount", "recommendLetterCount", "researchProposalCount", "includingDraft", "revisionTimes", "country", "degree"};

    public final String[] tutorialServicePriceExtraFields = {"lessonCount", "includingPlayback", "isFreeAnswer", "isCustomize", "isExplainQuestion"};

    public final String[] homeworkServicePriceExtraFields = {"homeworkCount", "includingOriginal", "includingTutorial", "revisionTimes"};
}
