import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8787', // 백엔드 API 기본 URL
    withCredentials: true, // 쿠키 기반 세션 인증을 위해 필요
});

export default api;
