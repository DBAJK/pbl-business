<template>
  <div :class="{ container: true, 'summary-view': !isDetailed}">
    <!-- 검색 조건 그리드 -->
    <div class="search-grid">
      <h2>사업자 검색</h2>
      <input type="text" v-model="businessName" placeholder="사업자명 입력" />
      <input type="text" v-model="registrationNumber" placeholder="사업자 번호 입력" />
      <input type="text" v-model="detailedAddress" placeholder="검색 주소 입력" />
      <button @click="searchBusiness">조회</button>
      <!-- 요약/상세보기 버튼 -->
      <button v-if="isDetailed" @click="showSummary">요약</button>
      <button v-else @click="showDetails">상세</button>
      <div class="userFunc">
        <a @click="logout">logout</a>
      </div>
      <div v-if="sessionInfo && sessionInfo.role == 관리자" class="adFunc">
      <a @click="goUserInfoForm">회원 정보</a>        
    </div>
    </div>

    <!-- 사업자 정보 그리드 (상세 화면일 때만 표시) -->
    <div v-if="isDetailed" class="info-grid">
      <h1>사업자 정보</h1>
      <div>
        <label>폐기물 처리 방법 선택:</label> 
        <button @click="goEmailForm">이메일</button>
      </div>
      <div>
        <label>
          <input type="radio" v-model="selectedWasteTreatment" value="" /> 전체
        </label>
        <label>
          <input type="radio" v-model="selectedWasteTreatment" value="301001" /> 소각
        </label>
        <label>
          <input type="radio" v-model="selectedWasteTreatment" value="301002" /> 매립
        </label>
        <label>
          <input type="radio" v-model="selectedWasteTreatment" value="301003" /> 재활용
        </label>
        <label>
          <input type="radio" v-model="selectedWasteTreatment" value="301004" /> 기타
        </label>
      </div>
      <table class="table table-bordered table-hover dt-responsive">
        <thead>
          <tr>
            <th>Index</th>
            <th>사업장명</th>
            <th>사업자번호</th>
            <th>진위여부</th>
            <th>주소</th>
            <th>페기물 처리 방법</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(business, index) in filteredBusinesses" :key="business.id">
            <td>{{ index + 1 }}</td>
            <td>{{ business.businessName }}</td>
            <td>{{ business.registrationNumber }}</td>
            <td>{{ business.status }} <button @click="seizrSttusBtn(business.registrationNumber)">상태 확인</button></td>
            <td>{{ business.detailedAddress }}</td>
            <td>{{ business.processMthCd }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 지도 그리드 -->
    <div :class="['map-grid', { 'map-centered': !isDetailed }]">
      <h2>지도</h2>
      <div id="map" :style="mapStyle"></div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex';

export default {
  data() {
    return {
      map: null,
      isDetailed: false,
      filteredBusinesses: [], 
      businessName: "",
      registrationNumber: "",
      detailedAddress: "",
      selectedWasteTreatment: '',
    };
  },
  computed: {
    mapStyle() {
      return this.isDetailed
        ? { width: "100%", height: "600px" }
        : { width: "80%", height: "800px", margin: "0 auto" };
    },
    ...mapState({
      sessionInfo: state => state.sessionInfo
    }),
    // filteredBusinesses() {
    //   if (this.selectedWasteTreatment) {
    //     return this.businesses.filter(business => business.processMthCd  === this.selectedWasteTreatment);
    //   }
    //   return this.businesses;
    // }
  },
  mounted() {
    if (window.kakao && window.kakao.maps) {
      this.loadMap();
    } else {
      this.loadScript();
    }
  },
  methods: {
    ///  요약, 상세 화면 변환
    showSummary() {
      this.isDetailed = false;
    },
    showDetails() {
      this.isDetailed = true;
    },
    goUserInfoForm() {
      this.$router.push("/UserInfoForm"); // 유저 정보 페이지로 이동
    },
    goEmailForm() {
      this.$router.push("/EmailForm"); // 이메일 페이지로 이동
    },
    async searchBusiness() { // 검색 버튼 클릭
      try{
        const response = await this.$axios.post('/business/getInfo', {
          registrationNumber : this.registrationNumber,
          detailedAddress : this.detailedAddress,
          businessName : this.businessName
        });
        this.filteredBusinesses = response.data; 
        console.log("사업자 목록:", this.filteredBusinesses);
      } catch(error){
        console.error("API 호출 에러:", err.message);
        alert('데이터를 불러오는 중 오류가 발생했습니다.');
      }
    },
    loadMap() { //지도 호출
      const container = document.getElementById("map");
      const options = {
        center: new window.kakao.maps.LatLng(37.555246, 126.972292),
        level: 3,
      };
      this.map = new window.kakao.maps.Map(container, options);
    },
    loadScript() {
      const script = document.createElement("script");
      script.src =
        "//dapi.kakao.com/v2/maps/sdk.js?autoload=false&appkey=***REMOVED***";
      script.onload = () => window.kakao.maps.load(this.loadMap);
      document.head.appendChild(script);
    },
    async logout(){ // 로그아웃 
      if (confirm("로그아웃하시겠습니까?")) {
        try{
          const response = await this.$axios.post('/users/logout');
          if(response.data == 1){
            this.$router.push("/");
          }
        } catch(error){
          console.error("관리자에게 문의하세요.");
        }
      }
    },
    async seizrSttusBtn(registrationNumber) {
      this.$axios
        .post('https://api.odcloud.kr/api/nts-businessman/v1/status?serviceKey=***REMOVED***', {
          b_no : [registrationNumber]
        }, {
          headers: {
            'Content-Type': 'application/json',
          },
          responseType: 'json',
        })
        .then((response) => {
          console.log(response.data);
        })
        .catch((error) => {
          console.error('Error response:', error.response);
        });
    },
  },
};
</script>

<style scoped>
.container {
  display: grid;
  grid-template-columns: 5fr 4fr;
}
.container.summary-view {
  grid-template-columns: 3fr; /* 요약 보기 시 열 크기 */
}

.search-grid {
  grid-column: 1 / 3;
  margin: 20px auto;
  text-align: center;
  padding: 20px;
  border-radius: 10px;
}

.search-grid h2 {
  font-size: 1.5em;
  color: #333;
  margin-bottom: 20px;
}

.search-grid input[type="text"] {
  width: 30%;
  padding: 10px;
  margin: 10px 5px;
  border: 1px solid #ccc;
  border-radius: 5px;
  box-sizing: border-box;
  font-size: 1em;
  background-color: #fff;
  transition: border-color 0.3s ease;
}

.search-grid input[type="text"]:focus {
  border-color: #42b983;
  outline: none;
}

.search-grid button {
  padding: 10px 20px;
  margin: 5px;
  border: none;
  border-radius: 5px;
  background-color: #42b983;
  color: white;
  font-size: 1em;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.search-grid button:hover {
  background-color: #38a169;
}

.search-grid a {
  font-weight: bold;
  cursor: pointer;
  text-decoration: none;
  margin: 5px;
}

.search-grid a:hover {
  text-decoration: underline;
}

.info-grid {
  background-color: #fff;
  padding: 15px;
  border: 1px solid #ddd;
  overflow-y: auto;
}

.map-grid {
  background-color: #fff;
  padding: 15px;
  border: 1px solid #ddd;
  min-height: 500px; /* 최소 높이 추가 */
}

.map {
  background-color: #fff;
  width: 100%;
  height: 100%;
}


.map-centered {
  text-align: center;
}

table {
  border-collapse: separate;
  border-spacing: 0;
  width: 100%;
}

th,
td {
  padding: 6px 15px;
}

th {
  background: #42b983;
  color: #fff;
  text-align: left;
}

td {
  border-right: 1px solid #c6c9cc;
  border-bottom: 1px solid #c6c9cc;
}

button {
  margin: 5px;
  padding: 10px 15px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}

button:hover {
  background-color: #0056b3;
}

@media (max-width: 768px) {
  .container {
    grid-template-columns: 1fr;
    grid-template-rows: auto;
  }

  .search-grid {
    grid-column: 1;
  }
}
</style>
