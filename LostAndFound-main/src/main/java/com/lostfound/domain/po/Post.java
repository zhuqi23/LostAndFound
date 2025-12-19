package com.lostfound.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 失物招领帖子表
 * </p>
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
@TableName("post")
@ApiModel(value="Post对象", description="失物招领帖子表")
public class Post implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "发布者ID")
    private Long userId;

    @ApiModelProperty(value = "类型：0-失物，1-招领")
    private Integer type;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "图片URL，逗号分隔")
    private String images;

    @ApiModelProperty(value = "地点")
    private String location;

    @ApiModelProperty(value = "发生时间")
    private String time;

    @ApiModelProperty(value = "联系人")
    private String contactName;

    @ApiModelProperty(value = "联系电话")
    private String contactPhone;

    @ApiModelProperty(value = "状态：0-进行中，1-已完成")
    private Integer status;

    @ApiModelProperty(value = "发布时间")
    private LocalDateTime createTime;
}
