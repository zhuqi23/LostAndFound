import request from '~/api/request';

Page({
  data: {
    postList: [],
    loading: true,
    keyword: ''
  },

  onLoad(options) {
    let { keyword } = options;
    if (keyword) {
      keyword = decodeURIComponent(keyword);
    }
    console.log('搜索关键词:', keyword);
    this.setData({ keyword });
    this.fetchPosts(keyword);
  },

  async fetchPosts(keyword) {
    this.setData({ loading: true });
    try {
      const res = await request(`/post/list?keyword=${encodeURIComponent(keyword)}`, 'GET');
      if (res.code === 200) {
        this.setData({
          postList: res.data || []
        });
      }
    } catch (e) {
      console.error(e);
      wx.showToast({ title: '搜索失败', icon: 'none' });
    } finally {
      this.setData({ loading: false });
    }
  },

  onDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/detail/index?id=${id}`
    });
  }
});
