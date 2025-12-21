package com.lostfound.common.enumerates;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

// 失物状态枚举: 0-未认领 1-已认领 2-已删除

@Getter
public enum LostItemStatus {
	UNCLAIMED(0, "未认领"),
	CLAIMED(1, "已认领"),
	DELETED(2, "已删除");

	@EnumValue
	private final int code;
	private final String desc;

	LostItemStatus(int code, String desc) {
		this.code = code;
		this.desc = desc;
	}

	// 通过code获取枚举
	public static LostItemStatus fromCode(int code) {
		for (LostItemStatus status : values()) {
			if (status.code == code) {
				return status;
			}
		}
		throw new IllegalArgumentException("未知的状态码: " + code);
	}

	// 可选：通过name获取枚举
	public static LostItemStatus fromName(String name) {
		try {
			return valueOf(name);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("未知的状态名: " + name);
		}
	}
}