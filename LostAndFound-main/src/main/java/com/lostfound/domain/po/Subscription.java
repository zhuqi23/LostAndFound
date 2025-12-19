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
@TableName("subscription")
public class Subscription implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String keyword;

    private LocalDateTime createTime;

    public Subscription() {}

    public Subscription(Long id, Long userId, String keyword, LocalDateTime createTime) {
        this.id = id;
        this.userId = userId;
        this.keyword = keyword;
        this.createTime = createTime;
    }
}
