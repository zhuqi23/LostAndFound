import request from '~/api/request';

Page({
  data: {
    detailData: {},
    currentDate: '',
    cardId: '',
    commentList: [],
    commentContent: '',
    showCommentInput: false
  },

  onLoad(options) {
    console.log('Detail page loaded with options:', options);
    // 获取当前用户信息
    const userInfo = wx.getStorageSync('userInfo');
    
    // 获取传递过来的卡片ID
    this.setData({
      cardId: options.id || 'unknown',
      currentUserId: userInfo ? userInfo.id : null
    });
    console.log('Card ID:', this.data.cardId);
    
    // 获取卡片详情
    this.getCardDetail();
    // 获取评论列表
    this.getCommentList();
    // 设置当前日期
    this.setCurrentDate();
  },

  onFinish() {
    wx.showModal({
      title: '提示',
      content: '确定该物品已找到或已归还吗？确认后将标记为已完成。',
      success: async (res) => {
        if (res.confirm) {
          try {
            const result = await request(`/post/${this.data.cardId}/finish`, 'PUT');
            if (result.code === 200) {
              wx.showToast({ title: '操作成功', icon: 'success' });
              this.getCardDetail(); // Refresh
            } else {
              wx.showToast({ title: result.msg || '操作失败', icon: 'none' });
            }
          } catch (e) {
            console.error(e);
            wx.showToast({ title: '网络错误', icon: 'none' });
          }
        }
      }
    });
  },

  // 格式化时间辅助函数
  formatTimeStr(time) {
      if (!time) return '';
      if (Array.isArray(time)) {
          const [year, month, day, hour, minute] = time;
          return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')} ${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}`;
      } else if (typeof time === 'string') {
          if (time.indexOf(',') !== -1) {
              const parts = time.split(',');
              if (parts.length >= 5) {
                  return `${parts[0]}-${parts[1].padStart(2, '0')}-${parts[2].padStart(2, '0')} ${parts[3].padStart(2, '0')}:${parts[4].padStart(2, '0')}`;
              }
          }
      }
      return time;
  },

  async getCardDetail() {
    try {
      if (!this.data.cardId || this.data.cardId === 'unknown') {
          return;
      }
      const res = await request(`/post/${this.data.cardId}`, 'GET');
      
      if (res.code === 200) {
        let data = res.data;
        // 格式化时间
        if (data.createTime) {
            data.createTime = this.formatTimeStr(data.createTime);
        }

        // 备份原始 location
        const rawLocation = data.location || '';
        
        // 解析 location (格式: 名称|纬度,经度|详细地址)
        if (rawLocation && rawLocation.indexOf('|') !== -1) {
            const parts = rawLocation.split('|');
            if (parts.length >= 2) {
                data.location = parts[0]; // 只显示名字，如 "珠江广场 (A座301)"
                const latLng = parts[1].split(',');
                if (latLng.length === 2) {
                    data.latitude = parseFloat(latLng[0]);
                    data.longitude = parseFloat(latLng[1]);
                }
                if (parts.length >= 3) {
                    data.address = parts[2]; // 详细地址
                }
            }
        } 
        
        // 处理 tags 里的 location 显示
        // 如果 tags 包含 location，也需要把它的文字处理干净
        // 同时如果 data.location 为空，尝试从 tag 中恢复 location 信息
        if (data.tags && data.tags.length > 0) {
            data.tags = data.tags.map(tag => {
                // 检查是否是 location 相关的 tag (通过 icon 或 内容格式)
                if (tag.icon === 'location' || (tag.text && tag.text.indexOf('|') !== -1)) {
                    const rawTagText = tag.text;
                    const parts = rawTagText.split('|');
                    const cleanText = parts[0];
                    
                    // 如果 data.location 为空，且这个 tag 看起来包含完整的 location 信息
                    if (!data.location && parts.length >= 2) {
                        data.location = cleanText;
                        const latLng = parts[1].split(',');
                        if (latLng.length === 2) {
                            data.latitude = parseFloat(latLng[0]);
                            data.longitude = parseFloat(latLng[1]);
                        }
                        if (parts.length >= 3) {
                            data.address = parts[2];
                        }
                    }

                    return { ...tag, text: cleanText };
                }
                return tag;
            });
        }

        this.setData({
          detailData: data,
        });
      } else {
        wx.showToast({
          title: res.msg || '获取详情失败',
          icon: 'none',
        });
      }
    } catch (error) {
      console.error('获取卡片详情失败:', error);
      wx.showToast({
        title: '获取详情失败',
        icon: 'none',
      });
    }
  },

  setCurrentDate() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    const dateStr = `${year}-${month}-${day}`;
    
    this.setData({
      currentDate: dateStr,
    });
  },

  onOpenLocation() {
    console.log('OpenLocation clicked, detailData:', this.data.detailData);
    const { location, latitude, longitude, address } = this.data.detailData;

    // 优先使用经纬度导航
    if (latitude && longitude) {
        console.log('Using coordinates:', latitude, longitude);
        wx.openLocation({
            latitude: latitude,
            longitude: longitude,
            name: location, // 地点名称
            address: address || location, // 详细地址
            scale: 18
        });
        return;
    }
    
    // 如果没有经纬度（比如旧数据），则只复制文本
    if (!location) {
        console.log('No location data');
        return;
    }
    
    console.log('Using text location:', location);
    wx.showModal({
        title: '位置信息',
        content: location,
        confirmText: '复制',
        success: (res) => {
            if (res.confirm) {
                wx.setClipboardData({ data: location });
            }
        }
    });
  },

  onImageClick() {
    const imageUrl = this.data.detailData.url || '/static/image1.png';
    wx.previewImage({
      current: imageUrl, // 当前显示图片的http链接
      urls: [imageUrl] // 需要预览的图片http链接列表
    });
  },

  async getCommentList() {
    try {
        if (!this.data.cardId || this.data.cardId === 'unknown') return;
        const res = await request(`/comment/list/${this.data.cardId}`, 'GET');
        if (res.code === 200) {
            let list = res.data;
            if (list && list.length > 0) {
                list = list.map(item => {
                    if (item.createTime) {
                        item.createTime = this.formatTimeStr(item.createTime);
                    }
                    return item;
                });
            }
            this.setData({ commentList: list });
        }
    } catch (e) {
        console.error('获取评论失败', e);
    }
  },

  onShowCommentInput() {
      // Check login
      if (!this.data.currentUserId) {
          wx.navigateTo({ url: '/pages/login/login' });
          return;
      }
      this.setData({ showCommentInput: true });
  },

  onHideCommentInput() {
      this.setData({ showCommentInput: false });
  },

  onCommentInput(e) {
      this.setData({ commentContent: e.detail.value });
  },

  async onSendComment() {
      if (!this.data.commentContent.trim()) {
          wx.showToast({ title: '请输入内容', icon: 'none' });
          return;
      }
      
      try {
          wx.showLoading({ title: '发送中' });
          const res = await request('/comment/add', 'POST', {
              postId: this.data.cardId,
              content: this.data.commentContent
          });
          wx.hideLoading();
          
          if (res.code === 200) {
              wx.showToast({ title: '留言成功', icon: 'success' });
              this.setData({ 
                  commentContent: '',
                  showCommentInput: false
              });
              this.getCommentList(); // Refresh
          } else {
              wx.showToast({ title: res.msg || '留言失败', icon: 'none' });
          }
      } catch (e) {
          wx.hideLoading();
          console.error(e);
          wx.showToast({ title: '网络错误', icon: 'none' });
      }
  },

  onDeleteComment(e) {
      const id = e.currentTarget.dataset.id;
      wx.showModal({
          title: '提示',
          content: '确定删除这条留言吗？',
          success: async (res) => {
              if (res.confirm) {
                  try {
                      const result = await request(`/comment/${id}`, 'DELETE');
                      if (result.code === 200) {
                          wx.showToast({ title: '删除成功' });
                          this.getCommentList();
                      } else {
                        wx.showToast({ title: result.msg || '删除失败', icon: 'none' });
                      }
                  } catch (err) {
                      wx.showToast({ title: '网络错误', icon: 'none' });
                  }
              }
          }
      });
  },

  onCopyPhone(e) {
    const { phone } = e.currentTarget.dataset;
    if (phone) {
        wx.setClipboardData({
            data: phone,
            success() {
                wx.showToast({ title: '已复制' });
            }
        });
    }
  }
});