package com.lostfound.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(description = "帖子发布参数")
public class PostDTO {

    @ApiModelProperty(value = "类型：0-失物，1-招领", required = true)
    @NotNull(message = "类型不能为空")
    private Integer type;

    @ApiModelProperty(value = "标题", required = true)
    @NotBlank(message = "标题不能为空")
    private String title;

    @ApiModelProperty(value = "描述", required = true)
    @NotBlank(message = "描述不能为空")
    private String description;

    @ApiModelProperty(value = "图片URL列表")
    private List<String> images;

    @ApiModelProperty(value = "地点", required = true)
    @NotBlank(message = "地点不能为空")
    private String location;

    @ApiModelProperty(value = "发生时间")
    private String time;

    @ApiModelProperty(value = "联系人")
    private String contactName;

    @ApiModelProperty(value = "联系电话", required = true)
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    @ApiModelProperty(value = "状态：0-进行中，1-已完成，2-草稿")
    private Integer status;
}
