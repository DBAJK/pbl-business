import { createStore } from 'vuex';

export default createStore({
  state: {
    sessionInfo: null
  },
  getters: {
    getSessionInfo: (state) => state.sessionInfo
  },
  mutations: {
    setSessionInfo(state, sessionInfo) {
      state.sessionInfo = sessionInfo;
    }
  },
  actions: {
    async fetchSessionInfo({ commit }) {
      try {
        const response = await axios.post('/business/getSessionInfo');
        if (response.status === 200) {
          commit('setSessionInfo', response.data);  // 세션 정보 저장
        }
      } catch (error) {
        console.error('Failed to fetch session info:', error);
      }
    }
  }
});
