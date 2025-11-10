import { aidlinkAlova } from './index';

// 定义登录请求的类型
interface LoginRequest {
  username: string;
  password: string;
}

// 定义登录响应的类型
interface LoginResponse {
  accessToken: string;
  user: {
    name: string;
    role: string;
  };
}

/**
 * 用户登录
 * @param data 包含用户名和密码的 LoginRequest 对象
 * @returns Promise<LoginResponse>
 */
export function login(data: LoginRequest) {
  return aidlinkAlova.Post<LoginResponse>('/api/auth/login', data);
}
