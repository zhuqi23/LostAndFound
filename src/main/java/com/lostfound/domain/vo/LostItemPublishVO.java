package com.lostfound.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LostItemPublishVO implements Serializable {

	private String message;  // 上传后的提示信息
	private Long id;  // 失物id
	private String status;  // 提交状态
}
