package com.lostfound.controller;

import com.lostfound.common.result.Result;
import com.lostfound.domain.dto.PostDTO;
import com.lostfound.domain.vo.PostVO;
import com.lostfound.service.IPostService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/post")
@Api(tags = "帖子管理接口")
@Slf4j
public class PostController {

    @Autowired
    private IPostService postService;

    @PostMapping("/add")
    @ApiOperation("发布帖子")
    public Result publish(@Validated @RequestBody PostDTO postDTO) {
        log.info("发布帖子：{}", postDTO);
        postService.publish(postDTO);
        return Result.success();
    }
    
    @GetMapping("/list")
    @ApiOperation("获取帖子列表")
    public Result<List<PostVO>> list(@RequestParam(required = false) String keyword, @RequestParam(required = false) Integer type) {
        log.info("查询帖子列表, keyword: {}, type: {}", keyword, type);
        return Result.success(postService.listPosts(keyword, type));
    }

    @GetMapping("/my")
    @ApiOperation("获取我发布的帖子")
    public Result<List<PostVO>> listMyPosts(@RequestParam(required = false) Integer status) {
        return Result.success(postService.listMyPosts(status));
    }

    @GetMapping("/{id}")
    @ApiOperation("获取帖子详情")
    public Result<PostVO> getDetail(@PathVariable Long id) {
        PostVO postVO = postService.getPostDetail(id);
        if (postVO == null) {
            return Result.error("帖子不存在");
        }
        return Result.success(postVO);
    }

    @PutMapping("/{id}/finish")
    @ApiOperation("标记帖子为已完成")
    public Result finish(@PathVariable Long id) {
        postService.finishPost(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除帖子")
    public Result delete(@PathVariable Long id) {
        postService.deletePost(id);
        return Result.success();
    }

    @PostMapping("/upload")
    @ApiOperation("文件上传")
    public Result<String> upload(MultipartFile file) {
        log.info("文件上传: {}", file);
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        try {
            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            // 构造唯一文件名
            String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
            
            // TODO: 这里需要配置你的实际文件存储路径
            // 假设存放在 D:/upload/ 目录下
            String filePath = "D:/upload/" + fileName;
            
            File dest = new File(filePath);
            // 检测是否存在目录
            if (!dest.getParentFile().exists()) {
                dest.getParentFile().mkdirs();
            }
            
            file.transferTo(dest);
            
            // 返回访问路径 (假设你配置了静态资源映射)
            // 需要在 WebMvcConfiguration 中配置映射 /images/** -> D:/upload/
            String url = "http://localhost:8080/images/" + fileName;
            return Result.success(url);
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败");
        }
    }
}
