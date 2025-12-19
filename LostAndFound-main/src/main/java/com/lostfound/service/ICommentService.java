package com.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.domain.po.Comment;
import com.lostfound.domain.vo.CommentVO;
import java.util.List;

public interface ICommentService extends IService<Comment> {
    void addComment(Long postId, String content);
    List<CommentVO> listByPostId(Long postId);
    void deleteComment(Long id);
}
