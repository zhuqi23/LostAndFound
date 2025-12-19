Component({
  properties: {
    id: String,
    url: String,
    desc: String,
    tags: Array,
  },
  data: {},
  methods: {
    onCardTap() {
      console.log('Card tapped, ID:', this.data.id);
      // 直接使用字符串拼接，避免模板字符串可能的问题
      const detailUrl = '/pages/detail/index?id=' + this.data.id;
      console.log('Navigating to:', detailUrl);
      wx.navigateTo({
        url: detailUrl,
        fail: function(err) {
          console.error('Navigation failed:', JSON.stringify(err));
        },
        success: function(res) {
          console.log('Navigation success:', res);
        }
      });
    },
  },
});
