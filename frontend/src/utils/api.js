import axios from 'axios';
import router from '@/router';

// 같은 서버(백엔드가 빌드 결과를 제공)나 개발 서버 프록시를 통해 호출하므로 상대 경로를 쓴다
const api = axios.create({
    withCredentials: true, // 쿠키 기반 세션 인증
});

// 세션 만료 등으로 401 이 오면 로그인 화면으로 보낸다 (로그인 · 세션 조회 요청 자체는 제외)
const AUTH_URLS = ['/api/members/login', '/api/members/me'];

api.interceptors.response.use(
    (response) => response,
    (error) => {
        const status = error.response?.status;
        const url = error.config?.url || '';
        if (status === 401 && !AUTH_URLS.includes(url) && router.currentRoute.value.name !== 'LoginForm') {
            alert('로그인이 필요합니다.');
            router.push({ name: 'LoginForm' });
        }
        return Promise.reject(error);
    }
);

export default api;
