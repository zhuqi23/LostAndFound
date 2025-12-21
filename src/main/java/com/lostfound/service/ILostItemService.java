package com.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.domain.dto.LostItemPublishDTO;
import com.lostfound.domain.po.LostItem;
import com.lostfound.domain.vo.LostItemContactVO;
import com.lostfound.domain.vo.LostItemVO;

import java.util.List;

public interface ILostItemService extends IService<LostItem> {
	/*
	 * 保存发布的失物信息
	 * @param 发布dto
	 * @return 返回失物id
	 */
	Long publishLostItem(LostItemPublishDTO lostItemPublishDTO);

	/*
	 * 查询所有失物信息
	 * @return 失物列表
	 */
	List<LostItemVO> getAllLostItems();

	/*
	 * 查询指定id的失物信息
	 * @param id 失物id
	 * @return 失物信息
	 */
	LostItemVO getLostItemById(Long id);

	/*
	 * 查询指定关键词的失物信息
	 * @param keyword 关键词
	 * @return 失物列表
	 */
	List<LostItemVO> getLostItemSearch(String keyword);

	/*
	 * 查询指定失物id的联系人信息
	 * @param id 失物id
	 * @return 联系人信息
	 */
	LostItemContactVO getContact(Long id);

	/*
	 * 删除指定id的失物信息
	 * @param id 失物id
	 * @return 是否删除成功
	 */
	boolean deleteLostItem(Long id);
}
