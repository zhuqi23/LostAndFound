import config from '~/config';

const { baseUrl } = config;
const delay = config.isMock ? 500 : 0;
function request(url, method = 'GET', data = {}) {
  const header = {
    'content-type': 'application/json',
    // 有其他content-type需求加点逻辑判断处理即可
  };
  // 获取token，有就丢进请求头
  const tokenString = wx.getStorageSync('access_token');
  if (tokenString) {
    header.authentication = tokenString;
  }
  return new Promise((resolve, reject) => {
    wx.request({
      url: baseUrl + url,
      method,
      data,
      dataType: 'json', // 微信官方文档中介绍会对数据进行一次JSON.parse
      header,
      success(res) {
        setTimeout(() => {
          // 处理 401 未登录情况
          if (res.statusCode === 401) {
            wx.showToast({
                title: '请先登录',
                icon: 'none',
                duration: 2000
            });
            // 清除无效token
            wx.removeStorageSync('access_token');
            wx.removeStorageSync('userInfo');
            
            // 延迟跳转，让用户看清提示
            setTimeout(() => {
                wx.navigateTo({
                    url: '/pages/login/login'
                });
            }, 1000);
            
            // 返回reject防止后续逻辑执行
            reject({ code: 401, msg: '未登录' });
            return;
          }

          // 直接返回后端响应，让调用者处理
          resolve(res.data);
        }, delay);
      },
      fail(err) {
        setTimeout(() => {
          // 断网、服务器挂了都会fail回调，直接reject即可
          reject(err);
        }, delay);
      },
    });
  });
}

// 导出请求和服务地址
export default request;
