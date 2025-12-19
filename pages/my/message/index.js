import request from '~/api/request';

Page({
  data: {
    msgList: [],
    loading: true
  },

  onShow() {
    this.fetchMessages();
  },

  onPullDownRefresh() {
    this.fetchMessages();
  },

  async fetchMessages() {
    try {
      this.setData({ loading: true });
      const res = await request('/notification/list', 'GET');
      if (res.code === 200) {
        this.setData({
          msgList: res.data || []
        });
      }
    } catch (e) {
      console.error(e);
      wx.showToast({ title: '加载失败', icon: 'none' });
    } finally {
      this.setData({ loading: false });
      wx.stopPullDownRefresh();
    }
  },

  async onTapMsg(e) {
    const { id, relatedId, isRead } = e.currentTarget.dataset.item;
    
    // Mark as read
    if (!isRead) {
        request(`/notification/${id}/read`, 'PUT');
    }
    
    if (relatedId) {
        wx.navigateTo({
            url: `/pages/detail/index?id=${relatedId}`
        });
    }
  }
});
