import { createAlova } from 'alova';
import GlobalFetch from 'alova/fetch';

// 获取环境变量中的 AIDLINK API BASE URL
const AIDLINK_API_BASE_URL = import.meta.env.VITE_APP_AIDLINK_API_BASE_URL;

// 创建 alova 实例
export const aidlinkAlova = createAlova({
  // 假设在开发环境中，我们通过 Vite 代理将请求转发到后端
  // 生产环境中，可以直接使用完整的后端 URL
  baseURL: import.meta.env.DEV ? '/aidlink-api' : AIDLINK_API_BASE_URL,
  requestAdapter: GlobalFetch(),
  // 可以添加请求拦截器、响应拦截器等
  beforeRequest: (method) => {
    // 例如，添加认证 token
    // const token = localStorage.getItem('token');
    // if (token) {
    //   method.config.headers.Authorization = `Bearer ${token}`;
    // }
  },
  responded: {
    onSuccess: async (response) => {
      if (response.status >= 400) {
        throw new Error(response.statusText);
      }
      const json = await response.json();
      return json;
    },
    onError: async (err) => {
      // 统一处理请求错误
      console.error('Alova request error:', err);
      throw err;
    },
  },
});
