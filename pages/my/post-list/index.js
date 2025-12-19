import request from '~/api/request';

Page({
  data: {
    postList: [],
    loading: true
  },

  onLoad(options) {
    let title = '我的发布';
    if (options.status === '0') title = '进行中';
    if (options.status === '1') title = '已完成';
    if (options.status === '2') title = '草稿箱';
    wx.setNavigationBarTitle({ title });

    if (options.status) {
        this.setData({ status: options.status });
    }
    this.fetchPosts();
  },

  onPullDownRefresh() {
    this.fetchPosts();
  },

  async fetchPosts() {
    this.setData({ loading: true });
    try {
      let url = '/post/my';
      if (this.data.status !== undefined && this.data.status !== null) {
          url += `?status=${this.data.status}`;
      }
      const res = await request(url, 'GET');
      if (res.code === 200) {
        this.setData({
          postList: res.data || []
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

  onDelete(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要删除这条帖子吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            const result = await request(`/post/${id}`, 'DELETE');
            if (result.code === 200) {
              wx.showToast({ title: '删除成功', icon: 'success' });
              this.fetchPosts(); // Refresh list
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
  
  onDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/detail/index?id=${id}`
    });
  }
});
