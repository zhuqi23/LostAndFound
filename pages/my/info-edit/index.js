import request from '~/api/request';
import { areaList } from './areaData.js';

Page({
  data: {
    personInfo: {
      name: '',
      gender: 0,
      address: [],
      introduction: '',
      photos: [],
    },
    genderOptions: [
      {
        label: '男',
        value: 0,
      },
      {
        label: '女',
        value: 1,
      },
      {
        label: '保密',
        value: 2,
      },
    ],
    addressText: '',
    addressVisible: false,
    provinces: [],
    cities: [],

    gridConfig: {
      column: 3,
      width: 160,
      height: 160,
    },
  },

  onLoad() {
    this.initAreaData();
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo && userInfo.id) {
        this.getPersonalInfo(userInfo.id);
    }
  },

  getPersonalInfo(userId) {
    request(`/user/info?userId=${userId}`, 'GET').then((res) => {
      if (res.code === 200) {
        const data = res.data;
        // 后端: 0女 1男 -> 前端: 0男 1女
        let gender = 2;
        if (data.sex === '1') gender = 0;
        if (data.sex === '0') gender = 1;

        this.setData({
          personInfo: {
            ...this.data.personInfo,
            name: data.name || '',
            gender: gender,
          }
        });
      }
    });
  },

  getAreaOptions(data, filter) {
    const res = Object.keys(data).map((key) => ({ value: key, label: data[key] }));
    return typeof filter === 'function' ? res.filter(filter) : res;
  },

  getCities(provinceValue) {
    return this.getAreaOptions(
      areaList.cities,
      (city) => `${city.value}`.slice(0, 2) === `${provinceValue}`.slice(0, 2),
    );
  },

  initAreaData() {
    const provinces = this.getAreaOptions(areaList.provinces);
    const cities = this.getCities(provinces[0].value);
    this.setData({ provinces, cities });
  },

  onAreaPick(e) {
    const { column, index } = e.detail;
    const { provinces } = this.data;

    // 更改省份则更新城市列表
    if (column === 0) {
      const cities = this.getCities(provinces[index].value);
      this.setData({ cities });
    }
  },

  showPicker(e) {
    const { mode } = e.currentTarget.dataset;
    this.setData({
      [`${mode}Visible`]: true,
    });
    if (mode === 'address') {
      const cities = this.getCities(this.data.personInfo.address[0]);
      this.setData({ cities });
    }
  },

  hidePicker(e) {
    const { mode } = e.currentTarget.dataset;
    this.setData({
      [`${mode}Visible`]: false,
    });
  },

  onPickerChange(e) {
    const { value, label } = e.detail;
    const { mode } = e.currentTarget.dataset;

    this.setData({
      [`personInfo.${mode}`]: value,
    });
    if (mode === 'address') {
      this.setData({
        addressText: label.join(' '),
      });
    }
  },

  personInfoFieldChange(field, e) {
    const { value } = e.detail;
    this.setData({
      [`personInfo.${field}`]: value,
    });
  },

  onNameChange(e) {
    this.personInfoFieldChange('name', e);
  },

  onGenderChange(e) {
    this.personInfoFieldChange('gender', e);
  },

  onIntroductionChange(e) {
    this.personInfoFieldChange('introduction', e);
  },

  onPhotosRemove(e) {
    const { index } = e.detail;
    const { photos } = this.data.personInfo;

    photos.splice(index, 1);
    this.setData({
      'personInfo.photos': photos,
    });
  },

  onPhotosSuccess(e) {
    const { files } = e.detail;
    this.setData({
      'personInfo.photos': files,
    });
  },

  onPhotosDrop(e) {
    const { files } = e.detail;
    this.setData({
      'personInfo.photos': files,
    });
  },

  onSaveInfo() {
    const { personInfo } = this.data;
    const userInfo = wx.getStorageSync('userInfo');
    
    if (!userInfo || !userInfo.id) {
        wx.showToast({ title: '请先登录', icon: 'none' });
        return;
    }

    // 前端: 0男 1女 -> 后端: 1男 0女
    const sex = personInfo.gender === 0 ? '1' : (personInfo.gender === 1 ? '0' : '2');

    const updateData = {
        id: userInfo.id,
        name: personInfo.name,
        sex: sex,
    };

    request('/user/update', 'POST', updateData).then(res => {
        if (res.code === 200) {
            wx.showToast({ title: '保存成功', icon: 'success' });
            // 更新本地存储
            const newUserInfo = { ...userInfo, nickName: personInfo.name };
            wx.setStorageSync('userInfo', newUserInfo);
            
            setTimeout(() => wx.navigateBack(), 1500);
        } else {
            wx.showToast({ title: '保存失败', icon: 'none' });
        }
    });
  },
});
