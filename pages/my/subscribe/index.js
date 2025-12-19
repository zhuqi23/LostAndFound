import request from '~/api/request';

Page({
  data: {
    subList: [],
    keyword: ''
  },

  onShow() {
    this.fetchSubs();
  },

  async fetchSubs() {
    try {
      const res = await request('/subscription/list', 'GET');
      if (res.code === 200) {
        this.setData({
          subList: res.data || []
        });
      }
    } catch (e) {
      console.error(e);
    }
  },

  onInput(e) {
      this.setData({ keyword: e.detail.value });
  },

  async onAdd() {
      const { keyword } = this.data;
      if (!keyword.trim()) return;

      try {
          wx.showLoading();
          const res = await request('/subscription/add', 'POST', { keyword });
          wx.hideLoading();
          
          if (res.code === 200) {
              wx.showToast({ title: '订阅成功' });
              this.setData({ keyword: '' });
              this.fetchSubs();
          } else {
              wx.showToast({ title: res.msg || '订阅失败', icon: 'none' });
          }
      } catch (e) {
          wx.hideLoading();
          console.error(e);
      }
  },

  onDelete(e) {
      const id = e.currentTarget.dataset.id;
      wx.showModal({
          title: '提示',
          content: '确定取消订阅吗？',
          success: async (res) => {
              if (res.confirm) {
                  await request(`/subscription/${id}`, 'DELETE');
                  this.fetchSubs();
              }
          }
      });
  }
});
