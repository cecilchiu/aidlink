import { defineStore } from 'pinia';
import { login } from '@/api/auth';

interface User {
  name: string;
  role: string;
  permissions?: { value: string }[]; // Add permissions property
}

interface AuthState {
  token: string | null;
  user: User | null;
  isLoading: boolean;
  error: Error | null;
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('accessToken'),
    user: null,
    isLoading: false,
    error: null,
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    currentUser: (state) => state.user,
    getToken: (state) => state.token,
  },
  actions: {
    async login(username: string, password: string) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await login({ username, password });
        this.token = response.accessToken;
        
        const userWithPermissions: User = {
          ...response.user,
          permissions: [],
        };
        if (response.user.role === 'ROLE_ADMIN' || response.user.role === 'ROLE_WORKER') {
          userWithPermissions.permissions.push({ value: 'dashboard_console' }, { value: 'dashboard_workplace' });
        }

        this.user = userWithPermissions;
        localStorage.setItem('accessToken', this.token);
        console.log('AuthStore: User set after login:', this.user); // ADDED LOG
        return true;
      } catch (e: any) {
        console.error('Login action error:', e);
        this.error = e;
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    setToken(token: string | null) {
      this.token = token;
      if (token) {
        localStorage.setItem('accessToken', token);
      } else {
        localStorage.removeItem('accessToken');
      }
    },
    setUser(user: User | null) {
      this.user = user;
    },
    logout() {
      this.token = null;
      this.user = null;
      localStorage.removeItem('accessToken');
    },
    async loadUserInfo() {
      if (this.token && !this.user) {
        this.isLoading = true;
        this.error = null;
        try {
          const dummyUser: User = {
            name: 'admin',
            role: 'ROLE_ADMIN',
            permissions: [{ value: 'dashboard_console' }, { value: 'dashboard_workplace' }],
          };
          this.user = dummyUser;
          return true;
        } catch (e: any) {
          console.error('loadUserInfo action error:', e);
          this.error = e;
          this.logout();
          return false;
        } finally {
          this.isLoading = false;
        }
      }
      return false;
    },
  },
});
