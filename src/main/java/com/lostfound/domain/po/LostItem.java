package com.lostfound.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lostfound.common.enumerates.LostItemStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 失物招领小程序失物表
 * 与数据库lost_item表对应
 * </p>
 *
 * @author zhuqi
 * @since 2025-12-21
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("lost_item")
@ApiModel(value = "LostItemsDTO", description = "失物招领信息传输对象")
public class LostItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "失物id")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;  // 失物id

	@ApiModelProperty(value = "失物名称")
	@TableField("name")
	private String name;  // 名称

	@ApiModelProperty(value = "失物类型")
	@TableField("type")
	private String type; // 类型

	@ApiModelProperty(value = "失物捡到的时间")
	@TableField("time")
	private LocalDate time;  // 捡到的时间

	@ApiModelProperty(value = "失物描述")
	@TableField("description")
	private String description; // 描述

	@ApiModelProperty(value = "图片路径")
	@TableField("image_url")
	private String imageUrl; // todo 图片路径

	@ApiModelProperty(value = "联系人信息")
	@TableField("contact_id")
	private Long contactId; // todo 联系人信息id

	@ApiModelProperty(value = "发布时间", example = "2023-05-01 12:00:00")
	@TableField("publish_time")
	private LocalDateTime publishTime;  // 发布时间

	@ApiModelProperty(value = "当前状态: 0-未认领 1-已认领 2-已删除")
	@TableField("status")
	private LostItemStatus status;  // 当前状态: 0-未认领 1-已认领 2-已删除

}
