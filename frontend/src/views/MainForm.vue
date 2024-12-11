<template>
  <div style="display: flex; justify-content: space-between; align-items: center; position: relative;">
    <div style="position: absolute; left: 50%; transform: translateX(-50%);">
      환영합니다, {{ sessionInfo.userName }}님!
    </div>
    <div v-if="sessionInfo.role._value === '관리자'" style="text-align: right; margin-left: auto;">
      관리자 메뉴 : 
      <a @click="goUserInfoForm">사용자 정보</a>
    </div>
  </div>
  <div class="main-grid" :class="{ container: true, 'summary-view': !isDetailed }">
    <!-- 검색 조건 그리드 -->
    <div class="search-grid">
      <h2>사업자 검색</h2>
      <input type="text" v-model="businessName" placeholder="사업자명 입력" />
      <input type="text" v-model="registrationNumber" placeholder="사업자 번호 입력" />
      <input type="text" v-model="detailedAddress" placeholder="검색 주소 입력" />
      <button @click="searchBusiness">조회</button>
      <div class="userFunc">
        <a v-if="isDetailed" @click="showSummary">요약</a>
        <a v-else @click="showDetails">상세</a>
        <a @click="logout">logout</a>
      </div>
      <!-- <div v-if="sessionInfo && sessionInfo.role == '관리자'" class="adFunc">
        <a @click="goUserInfoForm">회원 정보</a>
      </div> -->
    </div>

    <!-- 사업자 정보 그리드 (상세 화면일 때만 표시) -->
    <div v-if="isDetailed" class="info-grid">
      <h1>사업자 정보</h1>
      <a @click="upCmpy" style="text-align: right;">사업장 추가</a>

      <div>
        <label>폐기물 처리 방법 선택:</label>
        <div style="display: inline-block;">
          <label>
            <input type="radio" v-model="selectedWasteTreatment" value=""/> 전체
          </label>
          <label>
            <input type="radio" v-model="selectedWasteTreatment" value="301001"/> 소각
          </label>
          <label>
            <input type="radio" v-model="selectedWasteTreatment" value="301002"/> 매립
          </label>
          <label>
            <input type="radio" v-model="selectedWasteTreatment" value="301003"/> 재활용
          </label>
          <label>
            <input type="radio" v-model="selectedWasteTreatment" value="301004"/> 기타
          </label>
        </div>
      </div>
      <div class="pagination-container">
        <div class="pagination">
          <!-- 이전 버튼 -->
          <button 
            @click="changeGroup(-1)" 
            :disabled="currentGroupStart === 1">이전</button>
          <!-- 페이지 버튼 -->
          <span v-for="page in pageNumbers" :key="page">
            <a 
              @click="changePage(page)" 
              :class="{ active: page === currentPage }">{{ page }}</a>
          </span>
          <!-- 다음 버튼 -->
          <button 
            @click="changeGroup(1)" 
            :disabled="currentGroupEnd === totalPages">다음</button>
        </div>
        <div class="total-count">
          사업자 : {{ totalBusinesses }}
        </div>
        <button @click="saveBusinesses">저장</button>
        <button @click="goEmailForm">이메일</button>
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
          <tr
            v-for="(business, index) in paginatedBusinesses"
            :key="business.id"
            :class="{ editableRow: business.isEditable }"
          >
            <td>{{ (currentPage - 1) * itemsPerPage + index + 1 }}</td>
            <td>
              <input
                v-if="business.isEditable"
                type="text"
                v-model="business.businessName"
                placeholder="사업장명 입력"
              />
              <span v-else>{{ business.businessName }}</span>
            </td>
            <td>
              <input
                v-if="business.isEditable"
                type="text"
                v-model="business.registrationNumber"
                placeholder="사업자 번호 입력"
              />
              <span v-else>{{ business.registrationNumber }}</span>
            </td>
            <td>
              <span>{{ business.status }}</span>
              <button
                v-if="!business.isEditable"
                @click="seizrSttusBtn(business.registrationNumber)"
              > 확인
              </button>
            </td>
            <td>
              <input
                v-if="business.isEditable"
                type="text"
                v-model="business.detailedAddress"
                placeholder="주소 입력"
              />
              <span v-else>{{ business.detailedAddress }}</span>
            </td>
            <td>
              <select v-if="business.isEditable" v-model="business.processMthCd">
                <option value="">선택</option>
                <option value="301001">소각</option>
                <option value="301002">매립</option>
                <option value="301003">재활용</option>
                <option value="301004">기타</option>
              </select>
              <span v-else>{{ processMthCdMap[business.processMthCd] || "미정" }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 지도 그리드 -->
    <MapComponent :businesses="paginatedBusinesses" :isDetailed="true" />
  </div>
</template>

<script>
import MapComponent from "@/components/MapComponent.vue";
import { inject } from 'vue';

export default {
  components: {
    MapComponent,
  },
  name:"MainForm",
  inject: ['sessionInfo'],
  data() {
    return {
      isDetailed: false,
      filteredBusinesses: [],
      businessName: "",
      registrationNumber: "",
      detailedAddress: "",
      selectedWasteTreatment: "",
      processMthCdMap: {
        "301001": "소각",
        "301002": "매립",
        "301003": "재활용",
        "301004": "기타",
      },
      currentPage: 1,
      itemsPerPage: 20,
      pageGroupSize: 10, // 그룹당 페이지 수
      userId: "",
    };
  },
  setup() {
    // App.vue에서 제공한 sessionInfo를 inject로 가져오기
    const sessionInfo = inject('sessionInfo');
    return { sessionInfo };
  },

  // created() {
  //   // 페이지 로드 시 세션 값 가져오기
  //   this.userId = sessionStorage.getItem("userId");
  //   if (!this.userId) {
  //     alert("로그인이 필요합니다.");
  //     this.$router.push("/login"); // 로그인 화면으로 리다이렉트
  //   }
  // },
  computed: {
    totalBusinesses() {
      return this.filteredBusinesses.length;
    },
    paginatedBusinesses() {
      const businesses = this.filteredBusinesses || [];
      

      // 2. 필터링 로직
      const filteredBusinesses = this.selectedWasteTreatment
        ? businesses.filter(
            (business) => business.processMthCd === this.selectedWasteTreatment
          )
        : businesses;

      // 3. 페이지네이션 적용
      const startIndex = (this.currentPage - 1) * this.itemsPerPage;
      const endIndex = startIndex + this.itemsPerPage;

      return filteredBusinesses.slice(startIndex, endIndex);
    },
    
    totalPages() {
      return Math.ceil(this.totalBusinesses / this.itemsPerPage);
    },
    currentGroupStart() {
      return Math.floor((this.currentPage - 1) / this.pageGroupSize) * this.pageGroupSize + 1;
    },
    currentGroupEnd() {
      return Math.min(this.currentGroupStart + this.pageGroupSize - 1, this.totalPages);
    },
    pageNumbers() {
      const pages = [];
      for (let i = this.currentGroupStart; i <= this.currentGroupEnd; i++) {
        pages.push(i);
      }
      return pages;
    },
  },
  mounted() {
    this.searchBusiness();
  },
  methods: {
    showSummary() {
      this.isDetailed = false;
    },
    showDetails() {
      this.isDetailed = true;
    },
    goUserInfoForm() {
      this.$router.push("/UserInfoForm");
    },
    goEmailForm() {
      this.$router.push("/EmailForm");
    },
    upCmpy() { // 사업장 추가 버튼 클릭시 행 추가
      this.filteredBusinesses.unshift({
        businessName: "",
        registrationNumber: "",
        status: "",
        detailedAddress: "",
        processMthCd: "",
        isEditable: true,
      });
    },
    async searchBusiness() { // 사업자 검색 메서드
      try {
        const response = await this.$axios.post("/business/getInfo", {
          registrationNumber: this.registrationNumber,
          detailedAddress: this.detailedAddress,
          businessName: this.businessName,
        });
        this.filteredBusinesses = response.data.businesses;
      } catch (error) {
        console.error("API 호출 에러:", error.message);
        alert("데이터를 불러오는 중 오류가 발생했습니다.");
      }
    },
    changePage(page) { // 페이지 변경 메서드
      if (page > 0 && page <= this.totalPages) {
        this.currentPage = page;
      }
    },
    changeGroup(direction) { //이전, 다음 버튼에 대한 페이지 그룹 전환 메서드
      if (direction === -1 && this.currentGroupStart > 1) {
        this.currentPage = this.currentGroupStart - 1;
      } else if (direction === 1 && this.currentGroupEnd < this.totalPages) {
        this.currentPage = this.currentGroupEnd + 1;
      }
    },

    async seizrSttusBtn(registrationNumber) { // 사업장 저장 메서드
      try{
        const response = await this.$axios
          .post('https://api.odcloud.kr/api/nts-businessman/v1/status?serviceKey=***REMOVED***', {
              b_no : [registrationNumber]
            }, {
              headers: {
                'Content-Type': 'application/json',
              },
              responseType: 'json',
            }
          );
        const businessData = response.data.data?.[0];
        const statusCode = response.data?.status_code;
        const verificationStatus = businessData.b_stt_cd;
        const responseData = JSON.stringify(businessData);
        
        if (verificationStatus) {
          // Spring 컨트롤러로 전달
          await this.$axios.post('/business/bSttCdUp', { responseData, statusCode, verificationStatus, registrationNumber });
          alert('사업자 진위여부가 확인되었습니다!');
        }
      } catch (error) {
        console.error('API 호출 에러:', error.message);
        alert('상태 확인 중 오류가 발생했습니다.');
      }
    },

    
    async saveBusinesses() { // 새로운 저장 메서드
      const editableBusinesses = this.filteredBusinesses.filter((business) => business.isEditable);

      if (editableBusinesses.length === 0) {
        alert("저장할 사업장이 없습니다.");
        return;
      }

      for (const business of editableBusinesses) {
        try {
          const response = await this.$axios.post("/business/insertBusinessWste", {
            businessName: business.businessName,
            registrationNumber: business.registrationNumber,
            detailedAddress: business.detailedAddress,
            processMthCd: business.processMthCd,
          },{
          headers: {
            "Content-Type": "application/json", // 명시적으로 Content-Type 설정
          },
        });
          if (response.data == 1) {
            alert(`${business.businessName} 사업장 정보를 저장하였습니다.`);
            business.isEditable = false; // 저장 성공 시 비편집 상태로 변경
          } else {
            alert(`${business.businessName}은 폐기물 처리 사업장이 아닙니다\n사업장 정보를 정확히 입력해주세요.`);
          }
        } catch (error) {
          console.error(`사업장 ${business.businessName} 저장 중 오류:`, error.message);
        }
      }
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
  },
};
</script>
