package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.common.context.BaseContext;
import com.lostfound.common.exception.BaseException;
import com.lostfound.domain.dto.PostDTO;
import com.lostfound.domain.po.Post;
import com.lostfound.domain.vo.PostVO;
import com.lostfound.domain.vo.TagVO;
import com.lostfound.mapper.PostMapper;
import com.lostfound.service.IPostService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import com.lostfound.common.utils.WeChatUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.lostfound.domain.po.Subscription;
import com.lostfound.domain.po.Notification;
import com.lostfound.mapper.SubscriptionMapper;
import com.lostfound.mapper.NotificationMapper;
import org.springframework.scheduling.annotation.Async;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements IPostService {

    @Autowired
    private WeChatUtil weChatUtil;
    
    @Autowired
    private SubscriptionMapper subscriptionMapper;
    
    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void publish(PostDTO postDTO) {
        // Content Check
        String checkContent = postDTO.getTitle() + postDTO.getDescription();
        if (!weChatUtil.checkText(checkContent)) {
             throw new BaseException("内容包含敏感信息，请修改后重试");
        }

        String images = null;
        if (postDTO.getImages() != null && !postDTO.getImages().isEmpty()) {
            images = String.join(",", postDTO.getImages());
        }

        Post post = Post.builder()
                .userId(BaseContext.getCurrentId())
                .type(postDTO.getType())
                .title(postDTO.getTitle())
                .description(postDTO.getDescription())
                .images(images)
                .location(postDTO.getLocation())
                .time(postDTO.getTime())
                .contactName(postDTO.getContactName())
                .contactPhone(postDTO.getContactPhone())
                .status(postDTO.getStatus() != null ? postDTO.getStatus() : 0) // 默认进行中
                .createTime(LocalDateTime.now())
                .build();

        save(post);
        
        // Async check subscription (only for published posts)
        if (post.getStatus() == 0) {
            this.checkSubscriptionAndNotify(post);
        }
    }
    
    /**
     * Check keywords and notify users
     */
    private void checkSubscriptionAndNotify(Post post) {
        // Find all subscriptions
        List<Subscription> subList = subscriptionMapper.selectList(null);
        String text = (post.getTitle() + post.getDescription()).toLowerCase();
        
        for (Subscription sub : subList) {
            // Skip self
            if (sub.getUserId().equals(post.getUserId())) continue;
            
            if (text.contains(sub.getKeyword().toLowerCase())) {
                Notification notification = new Notification();
                notification.setUserId(sub.getUserId());
                notification.setType(2); // 2: Keyword match
                notification.setTitle("订阅提醒: " + sub.getKeyword());
                notification.setContent("有人发布了包含【" + sub.getKeyword() + "】的帖子：" + post.getTitle());
                notification.setRelatedId(post.getId());
                notification.setIsRead(false);
                notification.setCreateTime(LocalDateTime.now());
                
                notificationMapper.insert(notification);
            }
        }
    }

    @Override
    public List<PostVO> listPosts(String keyword, Integer type) {
        // 查询帖子
        QueryWrapper<Post> queryWrapper = new QueryWrapper<>();
        
        // 如果是搜索模式（有keyword），则不限制status，允许搜到已完成的
        // 如果不是搜索模式，则只显示进行中的
        if (!StringUtils.hasText(keyword)) {
            queryWrapper.eq("status", 0);
        }
        
        if (type != null) {
            queryWrapper.eq("type", type);
        }
        
        if (StringUtils.hasText(keyword)) {
            String cleanKeyword = keyword.trim();
            queryWrapper.and(wrapper -> 
                wrapper.like("title", cleanKeyword)
                       .or()
                       .like("description", cleanKeyword)
                       .or()
                       .like("location", cleanKeyword)
            );
        }
        
        queryWrapper.orderByDesc("create_time");
        
        List<Post> posts = list(queryWrapper);
        
        return posts.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<PostVO> listMyPosts(Integer status) {
        Long currentUserId = BaseContext.getCurrentId();
        QueryWrapper<Post> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", currentUserId);
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        List<Post> posts = list(queryWrapper);
        return posts.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public PostVO getPostDetail(Long id) {
        Post post = getById(id);
        if (post == null) {
            return null;
        }
        return convertToVO(post);
    }

    @Override
    public void deletePost(Long id) {
        Long currentUserId = BaseContext.getCurrentId();
        Post post = getById(id);
        
        if (post == null) {
            throw new BaseException("帖子不存在");
        }
        
        if (!post.getUserId().equals(currentUserId)) {
            throw new BaseException("无权删除此帖子");
        }
        
        removeById(id);
    }

    @Override
    public void finishPost(Long id) {
        Long currentUserId = BaseContext.getCurrentId();
        Post post = getById(id);
        
        if (post == null) {
            throw new BaseException("帖子不存在");
        }
        
        if (!post.getUserId().equals(currentUserId)) {
            throw new BaseException("无权操作此帖子");
        }
        
        post.setStatus(1); // 1: 已完成
        updateById(post);
    }

    private PostVO convertToVO(Post post) {
        List<TagVO> tags = new ArrayList<>();
        // 添加类型标签
        tags.add(TagVO.builder()
                .text(post.getType() == 0 ? "寻物" : "招领")
                .theme(post.getType() == 0 ? "danger" : "success")
                .build());
        // 添加地点标签
        tags.add(TagVO.builder()
                .text(post.getLocation())
                .theme("primary")
                .build());
        
        // 如果已完成，添加已完成标签
        if (post.getStatus() == 1) {
             tags.add(TagVO.builder()
                .text("已完成")
                .theme("default")
                .build());
        }
        // 如果是草稿
        if (post.getStatus() == 2) {
             tags.add(TagVO.builder()
                .text("草稿")
                .theme("warning")
                .build());
        }

        // 处理图片，取第一张作为封面
        String coverUrl = "";
        if (StringUtils.hasText(post.getImages())) {
            coverUrl = post.getImages().split(",")[0];
        } else {
            // 默认图片
            coverUrl = "/static/default_cover.png"; 
        }

        return PostVO.builder()
                .id(post.getId())
                .userId(post.getUserId())
                .type(post.getType())
                .title(post.getTitle())
                .desc(post.getDescription())
                .contactName(post.getContactName())
                .contactPhone(post.getContactPhone())
                .tags(tags)
                .url(coverUrl) 
                .status(post.getStatus())
                .createTime(post.getCreateTime())
                .build();
    }
}
