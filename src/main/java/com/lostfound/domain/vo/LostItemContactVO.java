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
public class LostItemContactVO implements Serializable {

	private Long id;  // 失物id
	private String name;  // 联系人姓名
	private String phone;  // 手机号码
}
