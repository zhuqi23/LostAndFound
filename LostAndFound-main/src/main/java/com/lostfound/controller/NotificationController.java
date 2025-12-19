package com.lostfound.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lostfound.common.context.BaseContext;
import com.lostfound.common.result.Result;
import com.lostfound.domain.po.Notification;
import com.lostfound.mapper.NotificationMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notification")
@Api(tags = "消息通知接口")
public class NotificationController {

    @Autowired
    private NotificationMapper notificationMapper;

    @GetMapping("/list")
    @ApiOperation("获取我的消息")
    public Result<List<Notification>> list() {
        Long userId = BaseContext.getCurrentId();
        QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        return Result.success(notificationMapper.selectList(queryWrapper));
    }

    @PutMapping("/{id}/read")
    @ApiOperation("标记已读")
    public Result read(@PathVariable Long id) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setIsRead(true);
        notificationMapper.updateById(notification);
        return Result.success();
    }
}
