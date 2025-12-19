import Message from 'tdesign-miniprogram/message/index';
import request from '~/api/request';

// 获取应用实例
// const app = getApp()

Page({
  data: {
    enable: false,
    swiperList: [],
    cardInfo: [],
    // 发布
    motto: 'Hello World',
    userInfo: {},
    hasUserInfo: false,
    canIUse: wx.canIUse('button.open-type.getUserInfo'),
    canIUseGetUserProfile: false,
    canIUseOpenData: wx.canIUse('open-data.type.userAvatarUrl') && wx.canIUse('open-data.type.userNickName'), // 如需尝试获取用户信息可改为false
  },
  // 生命周期
  async onReady() {
    this.refresh();
  },
  
  onLoad(option) {
    if (wx.getUserProfile) {
      this.setData({
        canIUseGetUserProfile: true,
      });
    }
    if (option.oper) {
      let content = '';
      if (option.oper === 'release') {
        content = '发布成功';
      } else if (option.oper === 'save') {
        content = '保存成功';
      }
      this.showOperMsg(content);
    }
  },
  onRefresh() {
    this.refresh();
  },
  async refresh() {
    this.setData({
      enable: true,
    });

    try {
        const res = await request('/post/list', 'GET');
        // 获取我发布的
        const myRes = await request('/post/my', 'GET');
        
        // 模拟轮播图
        const swiperList = [
          'https://tdesign.gtimg.com/mobile/demos/swiper1.png',
          'https://tdesign.gtimg.com/mobile/demos/swiper2.png',
        ];

        setTimeout(() => {
          this.setData({
              enable: false,
              swiperList: swiperList,
              cardInfo: res.code === 200 ? res.data : [],
              focusCardInfo: myRes.code === 200 ? myRes.data : [], // 更新为真实数据
          });
        }, 500);
    } catch(e) {
        console.error(e);
        this.setData({ enable: false });
    }
  },
  showOperMsg(content) {
    Message.success({
      context: this,
      offset: [120, 32],
      duration: 4000,
      content,
    });
  },
  goRelease() {
    wx.navigateTo({
      url: '/pages/release/index',
    });
  },
  
  onDeletePost(e) {
    const cardId = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要删除这条发布吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            wx.showLoading({ title: '删除中' });
            const res = await request(`/post/${cardId}`, 'DELETE');
            wx.hideLoading();
            
            if (res.code === 200) {
              wx.showToast({ title: '删除成功', icon: 'success' });
              // 重新刷新列表
              this.refresh();
            } else {
              wx.showToast({ title: res.msg || '删除失败', icon: 'none' });
            }
          } catch (err) {
            wx.hideLoading();
            wx.showToast({ title: '网络错误', icon: 'none' });
          }
        }
      }
    });
  },

  goToDetail(e) {
    // 从事件对象中获取卡片ID
    const cardId = e.currentTarget.dataset.id;
    console.log('Card tapped, ID:', cardId);
    
    // 导航到详情页
    wx.navigateTo({
      url: '/pages/detail/index?id=' + cardId,
      fail: function(err) {
        console.error('Navigation failed:', JSON.stringify(err));
      },
      success: function(res) {
        console.log('Navigation success:', res);
      }
    });
  },
});
