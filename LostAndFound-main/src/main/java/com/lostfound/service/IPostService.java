package com.lostfound.service;

import com.lostfound.domain.dto.PostDTO;
import com.lostfound.domain.po.Post;
import com.lostfound.domain.vo.PostVO;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface IPostService extends IService<Post> {
    void publish(PostDTO postDTO);
    List<PostVO> listPosts(String keyword, Integer type);
    List<PostVO> listMyPosts(Integer status); // 新增
    PostVO getPostDetail(Long id);
    void deletePost(Long id);
    void finishPost(Long id); // 新增
}
