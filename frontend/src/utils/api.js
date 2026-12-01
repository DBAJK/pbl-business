import axios from 'axios';

// 같은 서버(백엔드가 빌드 결과를 제공)나 개발 서버 프록시를 통해 호출하므로 상대 경로를 쓴다
const api = axios.create({
    withCredentials: true, // 쿠키 기반 세션 인증
});

export default api;
