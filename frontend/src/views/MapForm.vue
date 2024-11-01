<template>
  <div :class="{ container: isDetailed }">
    <!-- 검색 조건 그리드 -->
    <div class="search-grid">
      <h2>사업자 검색</h2>
      <input type="text" v-model="businessName" placeholder="사업자명 입력" />
      <input type="text" v-model="registrationNumber" placeholder="사업자 번호 입력" />
      <input type="text" v-model="detailedAddress" placeholder="검색 주소 입력" />
      <button @click="searchBusiness">검색</button>
      <br />

      <!-- 요약/상세보기 버튼 -->
      <div>
        <button @click="goUserInfoForm">회원 정보</button>
        <a v-if="isDetailed" @click="showSummary">요약</a>
        <a v-else @click="showDetails">상세보기</a>
      </div>
      &nbsp;&nbsp;&nbsp;
      <a @click="logout">logout</a>
    </div>

    <!-- 사업자 정보 그리드 (상세 화면일 때만 표시) -->
    <div v-if="isDetailed" class="info-grid">
      <h1>사업자 정보</h1>
      <table class="table table-bordered table-hover dt-responsive">
        <thead>
          <tr>
            <th>Index</th>
            <th>사업장명</th>
            <th>사업자번호</th>
            <th>사업자 진위여부</th>
            <th>사업자 주소</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(business, index) in filteredBusinesses" :key="business.id">
            <td>{{ index + 1 }}</td>
            <td>{{ business.businessName }}</td>
            <td>{{ business.registrationNumber }}</td>
            <td>{{ business.status }} <button>상태 확인</button></td>
            <td>{{ business.detailedAddress }}</td>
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
export default {
  data() {
    return {
      map: null,
      isDetailed: false,
      searchQuery: "",
      list:[],
      filteredBusinesses: [], 
    };
  },
  computed: {
    mapStyle() {
      return this.isDetailed
        ? { width: "100%", height: "600px" }
        : { width: "80%", height: "800px", margin: "0 auto" };
    },
    // filteredBusinesses() {
    //   return this.businesses.filter((business) =>
    //     business.name.includes(this.searchQuery)
    //   );
    // },
  },
  mounted() {
    if (window.kakao && window.kakao.maps) {
      this.loadMap();
    } else {
      this.loadScript();
    }
    // this.fnGetList();
  },
  methods: {
    searchBusiness() {
      //검색 버튼 클릭
      console.log("검색 조건:", this.searchQuery);
      this.fnGetList();
    },
    loadMap() {
      const container = document.getElementById("map");
      const options = {
        center: new window.kakao.maps.LatLng(33.450701, 126.570667),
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
    logout() {
      if (confirm("로그아웃하시겠습니까?")) {
        this.$router.push("/");
      }
    },
    showSummary() {
      this.isDetailed = false;
    },
    showDetails() {
      this.isDetailed = true;
    },
    async fnGetList(){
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
    goUserInfoForm() {
      this.$router.push("/UserInfoForm"); // 회원가입 페이지로 이동
    },
  },
};
</script>

<style scoped>
.container {
  display: grid;
  grid-template-columns: 1fr 2fr;
  grid-template-rows: 200px 1fr;
  grid-gap: 10px;
  height: 100vh;
}

.search-grid {
  grid-column: 1 / 3;
  padding: 15px;
}

.info-grid {
  background-color: #fff;
  padding: 15px;
  border: 1px solid #ddd;
  overflow-y: auto;
}

.map-grid {
  background-color: #e9ecef;
  padding: 15px;
  border: 1px solid #ddd;
}

.map {
  width: 100%;
  height: 100%;
  background-color: #ddd; /* 지도 API가 들어갈 자리 */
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
  padding: 10px 15px;
  background-color: #007bff;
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
