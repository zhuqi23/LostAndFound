import request from '~/api/request';

Page({
  data: {
    phoneNumber: '',
    isPhoneNumber: false,
    isCheck: false,
    isSubmit: false,
    isPasswordLogin: false,
    passwordInfo: {
      account: '',
      password: '',
    },
    radioValue: '',
  },

  /* 自定义功能函数 */
  changeSubmit() {
    if (this.data.isPasswordLogin) {
      if (this.data.passwordInfo.account !== '' && this.data.passwordInfo.password !== '' && this.data.isCheck) {
        this.setData({ isSubmit: true });
      } else {
        this.setData({ isSubmit: false });
      }
    } else if (this.data.isPhoneNumber && this.data.isCheck) {
      this.setData({ isSubmit: true });
    } else {
      this.setData({ isSubmit: false });
    }
  },

  // 手机号变更
  onPhoneInput(e) {
    const isPhoneNumber = /^[1][3,4,5,7,8,9][0-9]{9}$/.test(e.detail.value);
    this.setData({
      isPhoneNumber,
      phoneNumber: e.detail.value,
    });
    this.changeSubmit();
  },

  // 用户协议选择变更
  onCheckChange(e) {
    const { value } = e.detail;
    this.setData({
      radioValue: value,
      isCheck: value === 'agree',
    });
    this.changeSubmit();
  },

  onAccountChange(e) {
    this.setData({ passwordInfo: { ...this.data.passwordInfo, account: e.detail.value } });
    this.changeSubmit();
  },

  onPasswordChange(e) {
    this.setData({ passwordInfo: { ...this.data.passwordInfo, password: e.detail.value } });
    this.changeSubmit();
  },

  // 切换登录方式
  changeLogin() {
    this.setData({ isPasswordLogin: !this.data.isPasswordLogin, isSubmit: false });
  },

  async login() {
    try {
      if (this.data.isPasswordLogin) {
        const res = await request('/login/postPasswordLogin', 'post', { data: this.data.passwordInfo });
        if (res.success) {
          wx.setStorageSync('access_token', res.data.token);
          wx.switchTab({
            url: `/pages/my/index`,
          });
        }
      } else {
        const res = await request('/login/getSendMessage', 'get');
        if (res.success) {
          wx.navigateTo({
            url: `/pages/loginCode/loginCode?phoneNumber=${this.data.phoneNumber}`,
          });
        }
      }
    } catch (error) {
      console.error('登录请求失败:', error);
      wx.showToast({
        title: '网络错误，请稍后重试',
        icon: 'none'
      });
    }
  },



  // 微信登录 - 简化的登录流程（只处理登录，不处理用户信息授权）
  async wechatLogin() {
    // 显示加载提示
    wx.showLoading({
      title: '登录中...',
    });
    
    // 定义重试次数和延迟
    const MAX_RETRIES = 2;
    let retries = 0;
    
    while (retries <= MAX_RETRIES) {
      try {
        // 1. 首先调用wx.login获取登录凭证
        console.log(`尝试获取微信登录凭证(第${retries + 1}次)...`);
        const loginRes = await wx.login();
        
        // 检查是否获取到code
        if (!loginRes.code) {
          throw new Error('获取登录凭证失败');
        }
        
        console.log('微信登录code:', loginRes.code);
        
        // 2. 调用后端的微信登录接口
        console.log('调用后端微信登录接口...');
        const res = await request('/user/wxlogin', 'post', {
          code: loginRes.code
        });
        console.log('登录响应数据:', res);
        
        wx.hideLoading();
        
        // 3. 检查登录是否成功
        if (res.code === 200 && res.data) {
          console.log('登录成功，保存token和基本用户信息');
          
          // 确保token存在并保存
          if (res.data.token) {
            wx.setStorageSync('access_token', res.data.token);
            console.log('Token已保存到本地存储');
          } else {
            console.error('登录响应中没有找到token字段');
            wx.showToast({
              title: '登录信息不完整',
              icon: 'none'
            });
            return;
          }
          
          // 4. 保存基本用户信息（不包含昵称和头像，这些将在个人页面通过新方式设置）
          const userInfo = {
            id: res.data.id || '',
            hasUserInfo: false // 标记未设置用户信息
          };
          
          wx.setStorageSync('userInfo', userInfo);
          console.log('基本用户信息已保存:', userInfo);
          
          // 5. 提示用户登录成功，并引导到个人页面设置头像昵称
          setTimeout(() => {
            wx.showModal({
              title: '登录成功',
              content: '您已成功登录，可在个人页面设置头像和昵称',
              showCancel: false,
              confirmText: '知道了',
              success: () => {
                wx.switchTab({
                  url: '/pages/my/index'
                });
              }
            });
          }, 500);
          
          return; // 登录成功，退出循环
        } else {
          // 后端返回错误
          console.error('后端登录失败:', res);
          wx.hideLoading();
          wx.showToast({
            title: res?.msg || '登录失败，请重试',
            icon: 'none'
          });
          return;
        }
      } catch (error) {
        console.error(`登录错误(第${retries + 1}次):`, error);
        retries++;
        
        // 如果是最后一次重试或者是用户相关错误，不继续重试
        if (retries > MAX_RETRIES || 
            (error.errMsg && error.errMsg.includes('user deny'))) {
          wx.hideLoading();
          wx.showToast({
            title: '登录失败，请检查网络后重试',
            icon: 'none'
          });
          return;
        }
        
        // 重试前等待一小段时间
        await new Promise(resolve => setTimeout(resolve, 100));
      }
    }
  },
});
