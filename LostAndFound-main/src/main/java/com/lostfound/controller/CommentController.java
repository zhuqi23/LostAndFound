package com.lostfound.controller;

import com.lostfound.common.result.Result;
import com.lostfound.domain.vo.CommentVO;
import com.lostfound.service.ICommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
@Api(tags = "评论管理接口")
public class CommentController {

    @Autowired
    private ICommentService commentService;

    @PostMapping("/add")
    @ApiOperation("发表评论")
    public Result add(@RequestBody Map<String, Object> params) {
        Long postId = Long.valueOf(params.get("postId").toString());
        String content = (String) params.get("content");
        commentService.addComment(postId, content);
        return Result.success();
    }

    @GetMapping("/list/{postId}")
    @ApiOperation("获取帖子评论")
    public Result<List<CommentVO>> list(@PathVariable Long postId) {
        return Result.success(commentService.listByPostId(postId));
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除评论")
    public Result delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }
}
