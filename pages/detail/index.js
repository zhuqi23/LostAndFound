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

  async getCardDetail() {
    try {
      if (!this.data.cardId || this.data.cardId === 'unknown') {
          return;
      }
      const res = await request(`/post/${this.data.cardId}`, 'GET');
      
      if (res.code === 200) {
        this.setData({
          detailData: res.data,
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
            this.setData({ commentList: res.data });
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