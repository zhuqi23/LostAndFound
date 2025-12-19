import useToastBehavior from '~/behaviors/useToast';

Page({
  behaviors: [useToastBehavior],
  data: {
    menuData: [
      [
        {
          title: '账号与安全',
          url: '/pages/my/info-edit/index',
          icon: 'secured',
          type: 'security'
        },
        {
          title: '清除缓存',
          url: '',
          icon: 'clear',
          type: 'clear-cache'
        }
      ],
      [
        {
          title: '关于我们',
          url: '',
          icon: 'info-circle',
          type: 'about'
        },
        {
          title: '隐私政策',
          url: '',
          icon: 'file-copy',
          type: 'privacy'
        }
      ],
      [
        {
          title: '退出登录',
          url: '',
          icon: 'log-out',
          type: 'logout',
        },
      ],
    ],
  },

  onEleClick(e) {
    const { title, url, type } = e.currentTarget.dataset.data;
    
    if (url) {
        wx.navigateTo({ url });
        return;
    }
    
    switch (type) {
        case 'logout':
            this.logout();
            break;
        case 'clear-cache':
            this.clearCache();
            break;
        case 'about':
            this.showAbout();
            break;
        case 'privacy':
            this.showPrivacy();
            break;
        default:
            this.onShowToast('#t-toast', title);
    }
  },

  clearCache() {
    wx.showLoading({ title: '清理中...' });
    setTimeout(() => {
        wx.hideLoading();
        wx.showToast({
            title: '缓存已清除',
            icon: 'success'
        });
    }, 1000);
  },

  showAbout() {
    wx.showModal({
        title: '关于我们',
        content: '失物招领小程序\n版本: 1.0.0\n致力于帮助校园同学找回丢失物品。',
        showCancel: false,
        confirmText: '了解'
    });
  },

  showPrivacy() {
      wx.showModal({
        title: '隐私政策',
        content: '我们非常重视您的隐私保护...\n(此处展示隐私协议内容)',
        showCancel: false,
        confirmText: '同意'
    });
  },

  // 退出登录函数
  logout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            // 清除所有可能的登录相关数据
            wx.removeStorageSync('access_token');
            wx.removeStorageSync('userInfo');
            wx.removeStorageSync('personalInfo');
            
            // 强制清除所有缓存数据
            try {
              await wx.clearStorage();
            } catch (error) {
              console.log('清除缓存失败:', error);
            }
            
            // 显示退出成功提示
            wx.showToast({
              title: '退出成功',
              icon: 'success',
              duration: 1500
            });
            
            // 退出后跳转到首页
            setTimeout(() => {
              // 使用reLaunch强制重新启动小程序，清除所有页面栈
              wx.reLaunch({
                url: '/pages/home/index'
              });
            }, 1500);
          } catch (error) {
            console.error('退出登录失败:', error);
            wx.showToast({
              title: '退出失败，请重试',
              icon: 'none'
            });
          }
        }
      }
    });
  },
});
