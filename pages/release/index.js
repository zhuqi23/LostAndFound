import Message from 'tdesign-miniprogram/message/index';
import request from '../../api/request';
import { BASE_URL } from '../../config/index';

Page({
  data: {
    type: '0', // 0: 失物, 1: 招领
    title: '',
    desc: '',
    fileList: [], // 图片列表
    location: '',
    dateText: '',
    dateVisible: false,
    date: new Date().getTime(), // 默认今天
    contactName: '',
    contactPhone: '',
  },

  onLoad() {
    // 自动填入当前日期
    const now = new Date();
    this.setData({
      dateText: `${now.getFullYear()}-${now.getMonth() + 1}-${now.getDate()}`
    });
    
    // 如果已登录，可以自动填入用户信息中的手机号(如果有)
    const userInfo = wx.getStorageSync('userInfo');
    if(userInfo) {
      this.setData({
        contactName: userInfo.nickName || ''
      });
    }
  },

  // --- 表单输入处理 ---
  onTypeChange(e) { this.setData({ type: e.detail.value }); },
  onTitleInput(e) { this.setData({ title: e.detail.value }); },
  onDescInput(e) { this.setData({ desc: e.detail.value }); },
  onLocationInput(e) { this.setData({ location: e.detail.value }); },
  onContactNameInput(e) { this.setData({ contactName: e.detail.value }); },
  onContactPhoneInput(e) { this.setData({ contactPhone: e.detail.value }); },

  // --- 图片上传 ---
  handleAdd(e) {
    const { files } = e.detail;
    
    // 上传图片到服务器
    const uploadTasks = files.map(file => this.uploadFile(file));

    Promise.all(uploadTasks).then(uploadedFiles => {
        this.setData({
          fileList: [...this.data.fileList, ...uploadedFiles],
        });
    }).catch(err => {
        console.error('上传失败', err);
        Message.error({ context: this, content: '部分图片上传失败' });
    });
  },

  uploadFile(file) {
    return new Promise((resolve, reject) => {
        wx.uploadFile({
            url: `${BASE_URL}/post/upload`, 
            filePath: file.url,
            name: 'file',
            header: {
                'authentication': wx.getStorageSync('access_token')
            },
            success: (res) => {
                console.log('原始响应：', res.data);
                try {
                    // 兼容处理：有些时候 res.data 已经被微信自动转为对象了
                    let data = res.data;
                    if (typeof data === 'string') {
                        data = JSON.parse(data);
                    }
                    
                    // 修改判断条件：后端返回的code是200表示成功
                    if (data.code === 200) {
                        // 成功！
                        resolve({ ...file, url: data.data }); 
                    } else {
                        reject(data.msg || '服务端返回错误');
                    }
                } catch (e) {
                    console.error('解析失败', e);
                    reject('解析响应失败');
                }
            },
            fail: (err) => {
                console.error('网络请求失败', err);
                reject('网络错误');
            }
        });
    });
  },

  handleRemove(e) {
    const { index } = e.detail;
    const { fileList } = this.data;
    fileList.splice(index, 1);
    this.setData({ fileList });
  },

  // --- 地点选择 ---
  chooseLocation() {
    wx.chooseLocation({
      success: (res) => {
        this.setData({ location: res.name || res.address });
      },
      fail: (err) => {
        console.error('选择位置失败', err);
        // 如果是权限问题，可能需要引导用户打开权限
      }
    });
  },

  // --- 时间选择 ---
  showDatePicker() { this.setData({ dateVisible: true }); },
  hideDatePicker() { this.setData({ dateVisible: false }); },
  onDateConfirm(e) {
    const { value } = e.detail;
    this.setData({
      dateText: value,
      dateVisible: false,
    });
  },

  // --- 提交发布 ---
  async submitRelease() {
    this.submitPost(0); // 0: 正常发布
  },

  async saveDraft() {
    this.submitPost(2); // 2: 草稿
  },

  async submitPost(status) {
    const { type, title, desc, fileList, location, dateText, contactName, contactPhone } = this.data;

    // 1. 校验
    if (!title) return Message.error({ context: this, content: '请输入物品名称' });
    if (!desc) return Message.error({ context: this, content: '请输入详细描述' });
    if (!location) return Message.error({ context: this, content: '请输入地点' });
    if (!contactPhone) return Message.error({ context: this, content: '请输入联系电话' });

    // 2. 准备数据
    const postData = {
      type: parseInt(type),
      title,
      description: desc,
      images: fileList.map(f => f.url), // 这里的url已经是服务器返回的了
      location,
      time: dateText,
      contactName, // 注意字段名要和后端DTO一致
      contactPhone,
      status
    };

    try {
      wx.showLoading({ title: status === 2 ? '保存中...' : '发布中...' });
      
      // 3. 调用后端接口
      const res = await request('/post/add', 'POST', postData);
      
      wx.hideLoading();

      if (res.code === 200) {
          // 4. 成功跳转
          const msg = status === 2 ? '已存入草稿箱' : '发布成功';
          wx.showToast({ title: msg, icon: 'success' });
          
          setTimeout(() => {
            wx.reLaunch({
                url: '/pages/home/index?oper=release', 
            });
          }, 1500);
      } else {
          Message.error({ context: this, content: res.msg || (status === 2 ? '保存失败' : '发布失败') });
      }
      
    } catch (error) {
      wx.hideLoading();
      Message.error({ context: this, content: '操作失败，请重试' });
      console.error(error);
    }
  }
});
