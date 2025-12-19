/** 是否使用mock代替api返回 */
export const config = {
  useMock: false, // 关闭mock，连接真实后端
  baseUrl: 'http://localhost:8080' // 后端基础地址
};

export const BASE_URL = config.baseUrl;

export default { config, BASE_URL };
