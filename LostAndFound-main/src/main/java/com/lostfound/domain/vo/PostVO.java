package com.lostfound.domain.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PostVO {
    private Long id;
    private Long userId; // 发布者ID
    private Integer type; // 0-失物，1-招领
    private String title;
    private String desc; // 对应 description
    private String contactName;
    private String contactPhone;
    private List<TagVO> tags;
    private String url; // 第一张图片
    private Integer status; // 0-进行中，1-已完成
    private LocalDateTime createTime;
}
