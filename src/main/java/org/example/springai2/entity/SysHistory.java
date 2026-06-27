package org.example.springai2.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_history")
public class SysHistory implements Serializable {

    /**
     * 序列号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 聊天时间
     */
    private LocalDateTime datetime;

    /**
     * 聊天内容
     */
    private String content;

    /**
     * 角色
     */
    private String role;

    /**
     * 会话ID
     */
    private Long sessionid;
}