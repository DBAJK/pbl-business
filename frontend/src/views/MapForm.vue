<template>
  <div class="container">
    <!-- 검색 조건 그리드 -->
    <div class="search-grid">
      <h2>사업자 검색</h2>
      <input type="text" v-model="searchQuery" placeholder="사업자명 입력" />
      <input type="text" v-model="searchQuery" placeholder="사업자 번호 입력" />
      <input type="text" v-model="searchQuery" placeholder="검색 이름 입력" />
      <button @click="searchBusiness">검색</button>
      <br />

      <a @click="hiddenForm">요약</a>&nbsp;&nbsp;&nbsp;
      <a @click="showForm">상세보기</a>
    </div>
    <!-- 사업자 정보 그리드 -->
    <div class="info-grid">
      <h1>사업자 정보</h1>
      <table class="table table-bordered table-hover dt-responsive">
        <thead>
          <tr>
            <th>Index</th>
            <th>ID</th>
            <th>사업장명</th>
            <th>사업자번호</th>
            <th>사업자 진위여부</th>
            <th>사업자 주소</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="(business, index) in filteredBusinesses"
            :key="business.id"
          >
            <td>{{ index + 1 }}</td>
            <td>{{ business.id }}</td>
            <td>{{ business.name }}</td>
            <td>{{ business.registrationNumber }}</td>
            <td>{{ business.status }} <button>상태 확인</button></td>
            <td>{{ business.address }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 지도 그리드 -->
    <div class="map-grid">
      <h2>지도</h2>
      <!-- 지도 영역 -->
      <div id="map" style="width: 100%; height: 800px"></div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      searchQuery: "",
      businesses: [
        {
          id: "jgkim",
          name: "(주)자몽",
          registrationNumber: "111-11-11111",
          status: "계속사업자",
          address: "인천시 서구 ~~~",
        },
        // 다른 사업자 데이터를 여기에 추가
      ],
      map: null,
    };
  },
  computed: {
    filteredBusinesses() {
      // 검색 조건에 맞는 사업자 정보 필터링
      return this.businesses.filter((business) =>
        business.name.includes(this.searchQuery)
      );
    },
  },
  mounted() {
    if (window.kakao && window.kakao.maps) {
      this.loadMap();
    } else {
      // 이미 카카오맵 API가 로딩되어 있다면 바로 지도를 생성한다.
      this.loadScript();
    }
  },
  methods: {
    searchBusiness() {
      console.log("검색 조건:", this.searchQuery);
      // 검색 로직을 여기에 추가할 수 있습니다.
    },
    loadMap() {
      const container = document.getElementById("map"); // 지도를 담을 영역의 DOM 레퍼런스
      const options = {
        center: new window.kakao.maps.LatLng(33.450701, 126.570667), // 지도의 중심좌표
        level: 3, // 지도의 확대 수준
      };
      this.map = new window.kakao.maps.Map(container, options); // 지도 생성 및 객체 리턴
    },
    loadScript() {
      const script = document.createElement("script");
      script.src =
        "//dapi.kakao.com/v2/maps/sdk.js?autoload=false&appkey=***REMOVED***";
      script.onload = () => window.kakao.maps.load(this.loadMap);
      document.head.appendChild(script);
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
  padding: 20px;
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
