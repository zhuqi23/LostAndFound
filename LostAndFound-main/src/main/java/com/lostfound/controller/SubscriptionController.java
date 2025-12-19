package com.lostfound.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lostfound.common.context.BaseContext;
import com.lostfound.common.result.Result;
import com.lostfound.domain.po.Subscription;
import com.lostfound.mapper.SubscriptionMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/subscription")
@Api(tags = "订阅管理接口")
public class SubscriptionController {

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @PostMapping("/add")
    @ApiOperation("添加订阅")
    public Result add(@RequestBody Map<String, String> params) {
        String keyword = params.get("keyword");
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.error("关键词不能为空");
        }
        
        Long userId = BaseContext.getCurrentId();
        
        // 简单查重
        QueryWrapper<Subscription> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("keyword", keyword);
        if (subscriptionMapper.selectCount(queryWrapper) > 0) {
            return Result.error("已订阅该关键词");
        }
        
        Subscription sub = new Subscription();
        sub.setUserId(userId);
        sub.setKeyword(keyword);
        sub.setCreateTime(LocalDateTime.now());
        
        subscriptionMapper.insert(sub);
        return Result.success();
    }

    @GetMapping("/list")
    @ApiOperation("我的订阅列表")
    public Result<List<Subscription>> list() {
        Long userId = BaseContext.getCurrentId();
        QueryWrapper<Subscription> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        return Result.success(subscriptionMapper.selectList(queryWrapper));
    }

    @DeleteMapping("/{id}")
    @ApiOperation("取消订阅")
    public Result delete(@PathVariable Long id) {
        subscriptionMapper.deleteById(id);
        return Result.success();
    }
}
