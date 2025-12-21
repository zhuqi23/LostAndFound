package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.common.enumerates.LostItemStatus;
import com.lostfound.domain.dto.LostItemPublishDTO;
import com.lostfound.domain.po.LostItem;
import com.lostfound.domain.po.User;
import com.lostfound.domain.vo.LostItemContactVO;
import com.lostfound.domain.vo.LostItemVO;
import com.lostfound.mapper.LostItemMapper;
import com.lostfound.service.ILostItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class LostItemServiceImpl extends ServiceImpl<LostItemMapper, LostItem> implements ILostItemService {

	@Autowired
	private LostItemMapper LostItemMapper;
	@Autowired
	private com.lostfound.mapper.UserMapper UserMapper;

	@Override
	public Long publishLostItem(LostItemPublishDTO lostItemPublishDTO) {
		LostItem lostItem = LostItem.builder().build();
		BeanUtils.copyProperties(lostItemPublishDTO, lostItem);

		lostItem.setPublishTime(LocalDateTime.now());
		lostItem.setStatus(LostItemStatus.UNCLAIMED);

		boolean isSaved = this.save(lostItem);
		if (!isSaved) {
			throw new RuntimeException("失物信息保存失败");
		}
		return lostItem.getId();
	}

	@Override
	public List<LostItemVO> getAllLostItems() {
		QueryWrapper<LostItem> queryWrapper = new QueryWrapper<>();
		queryWrapper.ne("status", LostItemStatus.DELETED.getCode())
				.orderByAsc("status")          // 第一排序：状态升序
				.orderByDesc("publish_time");

//		 2. 查询失物列表
		List<LostItem> lostItemList = LostItemMapper.selectList(queryWrapper);

		if (lostItemList == null || lostItemList.isEmpty()) {
			return new ArrayList<>();
		}

		// 3. PO转换为VO
		return lostItemList.stream()
				.map(lostItem -> LostItemVO.builder()
					.id(lostItem.getId())
					.name(lostItem.getName())
					.type(lostItem.getType())
					.time(lostItem.getTime())
					.description(lostItem.getDescription())
					.imageUrl(lostItem.getImageUrl())
					.publishTime(lostItem.getPublishTime())
					.status(lostItem.getStatus().getDesc())
					.build())
				.collect(Collectors.toList());
	}

	@Override
	public LostItemVO getLostItemById(Long id) {
		QueryWrapper<LostItem> queryWrapper = new QueryWrapper<>();
		queryWrapper.ne("status", LostItemStatus.DELETED.getCode())
				.eq("id", id);

		LostItem lostItem = LostItemMapper.selectOne(queryWrapper);

		if (lostItem == null) {
			throw new RuntimeException("未找到该失物");
		}
		return LostItemVO.builder()
				.id(lostItem.getId())
				.name(lostItem.getName())
				.type(lostItem.getType())
				.time(lostItem.getTime())
				.description(lostItem.getDescription())
				.imageUrl(lostItem.getImageUrl())
				.publishTime(lostItem.getPublishTime())
				.status(lostItem.getStatus().getDesc())
				.build();
	}

	@Override
	public List<LostItemVO> getLostItemSearch(String keyword) {
		QueryWrapper<LostItem> queryWrapper = new QueryWrapper<>();
		queryWrapper.ne("status", LostItemStatus.DELETED.getCode())
				.orderByAsc("status")          // 第一排序：状态升序（已删除放最后）
				.orderByDesc("publish_time");

		String kw = "%" + keyword + "%";
		queryWrapper.and(wrapper -> wrapper
				.like("name", keyword)        // name包含关键词
				.or().like("type", keyword)   // type包含关键词
				.or().like("description", keyword)  // description包含关键词
		);

		List<LostItem> lostItemList = LostItemMapper.selectList(queryWrapper);
		if (Objects.equals(keyword, "") || lostItemList == null || lostItemList.isEmpty()) {
			return new ArrayList<>();
		}
		return lostItemList.stream()
				.map(lostItem -> LostItemVO.builder()
						.id(lostItem.getId())
						.name(lostItem.getName())
						.type(lostItem.getType())
						.time(lostItem.getTime())
						.description(lostItem.getDescription())
						.imageUrl(lostItem.getImageUrl())
						.publishTime(lostItem.getPublishTime())
						.status(lostItem.getStatus().getDesc())
						.build())
				.collect(Collectors.toList());
	}

	@Override
	public LostItemContactVO getContact(Long id) {
		QueryWrapper<LostItem> queryWrapper = new QueryWrapper<>();
		queryWrapper.ne("status", LostItemStatus.DELETED.getCode())
				.eq("id", id);
		LostItem lostItem = LostItemMapper.selectOne(queryWrapper);
		if (lostItem == null) {
			throw new RuntimeException("未找到该失物");
		}

		Long contactId = lostItem.getContactId();
		User user = UserMapper.selectById(contactId);

		if (user == null) {
			throw new RuntimeException("未找到该联系人");
		}

		return LostItemContactVO.builder()
				.id(user.getId())
				.name(user.getName())
				.phone(user.getPhone())
				.build();
	}

	@Override
	public boolean deleteLostItem(Long id) {
		QueryWrapper<LostItem> queryWrapper = new QueryWrapper<>();
		queryWrapper.ne("status", LostItemStatus.DELETED.getCode())
				.eq("id", id);
		LostItem lostItem = LostItemMapper.selectOne(queryWrapper);
		if (lostItem == null) {
			throw new RuntimeException("失物信息不存在");
		}

		LostItem updateItem = LostItem.builder()
				.id(id)
				.status(LostItemStatus.DELETED)
				.build();
		int update = LostItemMapper.updateById(updateItem);

		if (update != 1) {
			throw new RuntimeException("失物删除失败");
		}
		return true;
	}
}
