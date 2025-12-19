import request from '~/api/request';
import useToastBehavior from '~/behaviors/useToast';

Page({
  behaviors: [useToastBehavior],

  data: {
    isLoad: false,
    personalInfo: {},
    unreadCount: 0,
    gridList: [
      {
        name: '全部发布',
        icon: 'root-list',
        type: 'all',
        url: '/pages/my/post-list/index',
      },
      {
        name: '进行中',
        icon: 'search',
        type: 'progress',
        url: '/pages/my/post-list/index?status=0',
      },
      {
        name: '已完成',
        icon: 'upload',
        type: 'published',
        url: '/pages/my/post-list/index?status=1',
      },
      {
        name: '草稿箱',
        icon: 'file-copy',
        type: 'draft',
        url: '/pages/my/post-list/index?status=2',
      },
    ],

    settingList: [
      { name: '我的订阅', icon: 'notification-filled', type: 'subscribe', url: '/pages/my/subscribe/index' },
      { name: '消息中心', icon: 'chat', type: 'message', url: '/pages/my/message/index' },
      { name: '联系客服', icon: 'service', type: 'service' },
      { name: '设置', icon: 'setting', type: 'setting', url: '/pages/setting/index' },
    ],
  },

  onLoad() {
  },

  onShow() {
    console.log('进入个人页面，检查登录状态');
    // 检查本地存储中是否有token和用户信息
    const token = wx.getStorageSync('access_token');
    const userInfo = wx.getStorageSync('userInfo');
    
    console.log('本地存储的token:', token ? '已存在' : '不存在');
    console.log('本地存储的userInfo:', userInfo);
    
    if (token && userInfo && userInfo.id) {
      console.log('使用本地存储的用户信息');
      // 使用本地存储的用户信息，设置登录状态为已登录
      this.setData({
        isLoad: true,
        personalInfo: {
          // 将本地存储的用户信息映射到页面需要的格式
          id: userInfo.id,
          name: userInfo.nickName || '用户' + userInfo.id,
          image: userInfo.avatarUrl || '/static/avatar1.png',
          hasUserInfo: userInfo.hasUserInfo || false, // 确保读取 hasUserInfo
          // 其他字段可以根据需要添加默认值
          star: '普通用户',
          city: ''
        }
      });
      // Check unread message
      this.fetchUnreadCount();
    } else {
      // 未登录状态
      console.log('未找到token或用户信息，显示登录按钮');
      this.setData({
        isLoad: false,
        personalInfo: {}
      });
    }
  },

  async fetchUnreadCount() {
      try {
          const res = await request('/notification/list', 'GET');
          if (res.code === 200) {
              const list = res.data || [];
              const count = list.filter(item => !item.isRead).length;
              this.setData({ unreadCount: count });
              
              // 同步全局未读消息数量，确保切换Tab时状态一致
              const app = getApp();
              if (app && app.setUnreadNum) {
                  app.setUnreadNum(count);
              }
              
              // 更新当前页面的 Tab Bar 红点
              if (typeof this.getTabBar === 'function' && this.getTabBar()) {
                  this.getTabBar().setUnreadNum(count > 0 ? count : null);
              }
          }
      } catch (e) {
          console.error(e);
      }
  },

  onLogin(e) {
    wx.navigateTo({
      url: '/pages/login/login',
    });
  },

  onNavigateTo() {
    wx.navigateTo({
      url: `/pages/my/info-edit/index`
    });
  },
  
  // 昵称输入完成（失去焦点）时触发
  onNicknameBlur(e) {
    try {
      const nickName = e.detail.value;
      if (!nickName) return;
      console.log('用户输入昵称:', nickName);
      
      // 获取当前保存的用户信息
      const currentUserInfo = wx.getStorageSync('userInfo') || {};
      
      // 更新用户信息
      const updatedUserInfo = {
        ...currentUserInfo,
        nickName: nickName,
        hasUserInfo: true
      };
      
      // 保存更新后的用户信息到本地存储
      wx.setStorageSync('userInfo', updatedUserInfo);
      
      // 更新页面显示
      this.setData({
        personalInfo: {
          ...this.data.personalInfo,
          name: nickName,
          hasUserInfo: true
        }
      });
      
      // 同步到后端
      if (currentUserInfo.id) {
          request('/user/update', 'POST', { 
              id: currentUserInfo.id, 
              name: nickName 
          }).catch(err => console.error('同步昵称失败', err));
      }
      
      // 显示成功提示
      wx.showToast({
        title: '昵称设置成功',
        icon: 'success'
      });
      
    } catch (error) {
      console.error('设置昵称失败:', error);
    }
  },
  
  // 点击头像处理函数已移除，头像现在直接作为授权按钮使用
  // 授权逻辑已移至getUserInfo回调中

  // 选择头像后触发 - 使用微信官方推荐的头像选择能力
  onChooseAvatar(e) {
    try {
      console.log('用户选择头像事件:', e);
      
      // 获取用户选择的头像临时文件路径
      const { avatarUrl } = e.detail;
      console.log('选择的头像路径:', avatarUrl);
      
      // 获取当前保存的用户信息
      const currentUserInfo = wx.getStorageSync('userInfo') || {};
      
      // 更新用户信息
      const updatedUserInfo = {
        ...currentUserInfo,
        avatarUrl: avatarUrl,
        hasUserInfo: true
      };
      
      // 保存更新后的用户信息到本地存储
      wx.setStorageSync('userInfo', updatedUserInfo);
      console.log('用户头像已更新并保存到本地:', updatedUserInfo);
      
      // 更新页面显示
      this.setData({
        personalInfo: {
          ...this.data.personalInfo,
          image: avatarUrl
        }
      });
      
      // 显示成功提示
      wx.showToast({
        title: '头像设置成功',
        icon: 'success'
      });
    } catch (error) {
      console.error('处理头像选择失败:', error);
      wx.showToast({
        title: '头像设置失败',
        icon: 'none'
      });
    }
  },
  


  onSwitchUser() {
      wx.showModal({
          title: '切换测试身份',
          content: '输入用户ID (如: 1, 2, 3)',
          editable: true,
          placeholderText: '请输入ID',
          success: async (res) => {
              if (res.confirm && res.content) {
                  const userId = res.content;
                  try {
                      const result = await request(`/user/debug/login?userId=${userId}`, 'GET');
                      if (result.code === 200) {
                          const { token, id, openid } = result.data;
                          wx.setStorageSync('access_token', token);
                          wx.setStorageSync('userInfo', { id, openid, nickName: `测试用户${id}`, avatarUrl: '/static/avatar1.png' });
                          wx.showToast({ title: '切换成功', icon: 'success' });
                          setTimeout(() => {
                              this.onShow(); // Refresh
                          }, 1000);
                      } else {
                          wx.showToast({ title: '切换失败', icon: 'none' });
                      }
                  } catch (e) {
                      console.error(e);
                      wx.showToast({ title: '网络错误', icon: 'none' });
                  }
              }
          }
      });
  },

  onEleClick(e) {
    const { name, url } = e.currentTarget.dataset.data;
    if (url) return;
    this.onShowToast('#t-toast', name);
  },
});
