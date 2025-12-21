package com.lostfound.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LostItemPublishDTO implements Serializable {
	private String name;  // 失物名称
	private String type;  // 失物类型
	private LocalDate time;  // 失物捡到时间
	private String description;  // 失物描述
	private String imageUrl;  // 图片路径
	private Long contactId;  // 联系人信息id
}
