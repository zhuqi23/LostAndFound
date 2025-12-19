package com.lostfound.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.common.context.BaseContext;
import com.lostfound.common.exception.BaseException;
import com.lostfound.common.utils.WeChatUtil;
import com.lostfound.domain.po.Comment;
import com.lostfound.domain.po.Notification;
import com.lostfound.domain.po.Post;
import com.lostfound.domain.vo.CommentVO;
import com.lostfound.mapper.CommentMapper;
import com.lostfound.mapper.NotificationMapper;
import com.lostfound.mapper.PostMapper;
import com.lostfound.service.ICommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Autowired
    private PostMapper postMapper;
    
    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private NotificationMapper notificationMapper;
    
    @Autowired
    private WeChatUtil weChatUtil;

    @Override
    @Transactional
    public void addComment(Long postId, String content) {
        // Content Check
        if (!weChatUtil.checkText(content)) {
            throw new BaseException("内容包含敏感信息，请修改后重试");
        }
        
        Long userId = BaseContext.getCurrentId();
        
        // Check post exists
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BaseException("帖子不存在");
        }
        
        // Save comment
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        save(comment);

        // Notify post owner (if not self)
        if (!post.getUserId().equals(userId)) {
            Notification notification = new Notification();
            notification.setUserId(post.getUserId());
            notification.setType(1); // Comment
            notification.setTitle("新留言提醒");
            notification.setContent("有人在您的帖子[" + post.getTitle() + "]下留言了");
            notification.setRelatedId(postId);
            notification.setIsRead(false);
            notification.setCreateTime(LocalDateTime.now());
            
            notificationMapper.insert(notification);
        }
    }

    @Override
    public List<CommentVO> listByPostId(Long postId) {
        Long currentUserId = BaseContext.getCurrentId();
        List<CommentVO> list = commentMapper.listByPostId(postId);
        
        // Mark if it is my comment
        if (currentUserId != null) {
            list.forEach(vo -> vo.setMyComment(vo.getUserId().equals(currentUserId)));
        }
        return list;
    }

    @Override
    public void deleteComment(Long id) {
        Long userId = BaseContext.getCurrentId();
        Comment comment = getById(id);
        if (comment == null) {
            throw new BaseException("评论不存在");
        }
        
        // Check permission: comment owner or post owner
        Post post = postMapper.selectById(comment.getPostId());
        if (!comment.getUserId().equals(userId) && (post != null && !post.getUserId().equals(userId))) {
            throw new BaseException("无权删除此评论");
        }
        
        removeById(id);
    }
}
