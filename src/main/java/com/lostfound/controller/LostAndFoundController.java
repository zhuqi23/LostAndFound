package com.lostfound.controller;

import com.lostfound.common.result.Result;
import com.lostfound.domain.dto.LostItemPublishDTO;
import com.lostfound.domain.vo.*;
import com.lostfound.service.ILostItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// todo 从这里开始
/**
 * 失物招领接口（Knife4j会扫描这个Controller）
 *
 * @author clseven
 * @since 2025-12-21 01:00:00
 *
 */
@RestController
@RequestMapping("/api/lost")
@Api(tags = "失物招领管理接口") // Knife4j文档的分组标签
@Slf4j
public class LostAndFoundController {

	@Autowired
	private ILostItemService lostItemService;

	@PostMapping("/publish")
	@ApiOperation("发布失物招领")
	public Result<LostItemPublishVO> publishLostItem(@RequestBody LostItemPublishDTO lostItemPublishDTO) {
		// 这里写业务逻辑（比如调用Service保存失物信息）， 返回id
		log.info("发布失物信息：{}", lostItemPublishDTO);

		// todo 调用Service保存失物信息
		try {
			Long lostItemId = lostItemService.publishLostItem(lostItemPublishDTO);
			// 成功则
			LostItemPublishVO lostItemPublishVO = LostItemPublishVO.builder()
					.id(lostItemId)  // 失物id
					.message("发布成功")
					.status("success")
					.build();

			log.info("发布结果：{}", lostItemPublishVO);
			return Result.success(lostItemPublishVO);

		} catch (Exception e) {
			log.error("发布失败：{}", e.getMessage());
			return Result.error("发布失败");
		}
	}


	@PostMapping("/get_all")
	@ApiOperation("查询所有失物信息")
	public Result<List<LostItemVO>> getAllLostItems() {
		try {
			List<LostItemVO> list = lostItemService.getAllLostItems();
			return Result.success(list);
		} catch (Exception e) {
			log.error("查询失物列表失败：{}", e.getMessage(), e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}


	@PostMapping("/get_id")
	@ApiOperation("查询指定id的失物信息")
	public Result<LostItemVO> getLostItemById(@RequestBody Long id) {
		try {
			LostItemVO lostItem = lostItemService.getLostItemById(id);
			return Result.success(lostItem);
		} catch (Exception e) {
			log.error("查询指定id的失物信息失败：{}", e.getMessage(), e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}


	@PostMapping("/get_search")
	@ApiOperation("查询指定关键词的失物信息")
	public Result<List<LostItemVO>> getLostItemSearch(@RequestBody String keyword) {
		try {
			List<LostItemVO> list = lostItemService.getLostItemSearch(keyword);
			return Result.success(list);
		} catch (Exception e) {
			log.error("查询指定关键词的失物信息失败：{}", e.getMessage(), e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}


	@PostMapping("/get_contact")
	@ApiOperation("查询指定失物id的联系人信息")
	public Result<LostItemContactVO> getContact(@RequestBody Long id) {
		try {
			LostItemContactVO lostItemContactVO = lostItemService.getContact(id);
			return Result.success(lostItemContactVO);
		} catch (Exception e) {
			log.error("查询指定失物id的联系人信息失败：{}", e.getMessage(), e);
			return Result.error("查询失败：" + e.getMessage());
		}
	}


	@PostMapping("/delete_id")
	@ApiOperation("删除指定id的失物信息")
	public Result<String> deleteLostItemById(@RequestBody Long id) {
		try {
			boolean result = lostItemService.deleteLostItem(id);
			if (result) {
				return Result.success("删除成功");
			} else {
				return Result.error("删除失败");
			}
		} catch (Exception e) {
			log.error("删除指定id的失物信息失败：{}", e.getMessage(), e);
			return Result.error("删除失败：" + e.getMessage());
		}
	}

}