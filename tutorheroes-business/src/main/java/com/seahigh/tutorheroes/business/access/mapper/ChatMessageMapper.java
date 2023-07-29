package com.seahigh.tutorheroes.business.access.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seahigh.tutorheroes.business.DTO.ChatMessageQueryDTO;
import com.seahigh.tutorheroes.business.model.ChatMessage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/2
 * @description
 */
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    List<ChatMessage> iSelectChatMessage(@Param("query") ChatMessageQueryDTO chatMessageQueryDTO);
}
