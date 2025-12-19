package com.lostfound.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
@TableName("notification")
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer type; // 1-新评论，2-关键词匹配

    private String title;

    private String content;

    private Long relatedId;

    private Boolean isRead;

    private LocalDateTime createTime;
    
    // Add no-args constructor and all-args constructor manually or via lombok if @Builder causes issues with Mybatis
    public Notification() {}
    
    public Notification(Long id, Long userId, Integer type, String title, String content, Long relatedId, Boolean isRead, LocalDateTime createTime) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.content = content;
        this.relatedId = relatedId;
        this.isRead = isRead;
        this.createTime = createTime;
    }
}
