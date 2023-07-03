package com.seahigh.tutorheroes.business.constant;

/**
 * @author wangyonggang
 * @date 2023/7/3
 * @description
 */
public enum ChatMessageObjectNames {
    NORMAL("t:ChatMessage", "普通消息"),
    CUSTOM_OFFER("t:Quote", "报价单"),
    UPDATE_EXTENSION("RC:MsgExMsg", "扩展消息修改"),
    ;

    private final String name;

    private final String description;

    ChatMessageObjectNames(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static ChatMessageObjectNames getByName(String name) {
        for (ChatMessageObjectNames chatMessageObjectNames : ChatMessageObjectNames.values()) {
            if (chatMessageObjectNames.getName().equals(name)) {
                return chatMessageObjectNames;
            }
        }
        throw new IllegalArgumentException("No enum constant " + name);
    }
}
