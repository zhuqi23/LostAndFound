package com.lostfound.domain.vo;

import com.lostfound.common.enumerates.LostItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LostItemVO {
	private Long id;  // 失物id
	private String name;  // 名称
	private String type; // 类型
	private LocalDate time;  // 捡到的时间
	private String description; // 描述
	private String imageUrl; // todo 图片路径

	private LocalDateTime publishTime;  // 发布时间
	private String status;  // 当前状态: 0-未认领 1-已认领 2-已删除
}
