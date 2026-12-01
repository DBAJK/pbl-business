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
            :key="business.businessId || `new-${index}`"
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
              <span>{{ statusLabel(business.verificationStatus) }}</span>
              <button
                v-if="!business.isEditable"
                @click="seizrSttusBtn(business)"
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
      businesses: [],      // 현재 페이지 (서버 페이징)
      newRows: [],         // '사업장 추가'로 입력 중인 행 (저장 전)
      totalBusinesses: 0,  // 조건에 맞는 전체 건수
      businessName: "",
      registrationNumber: "",
      detailedAddress: "",
      selectedWasteTreatment: "",
      verificationStatusMap: {
        "01": "계속사업자",
        "02": "휴업자",
        "03": "폐업자",
      },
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
    paginatedBusinesses() {
      // 입력 중인 새 행을 현재 페이지 위에 함께 보여준다
      return [...this.newRows, ...this.businesses];
    },
    
    totalPages() {
      return Math.max(Math.ceil(this.totalBusinesses / this.itemsPerPage), 1);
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
  watch: {
    selectedWasteTreatment() { // 처리 방법 필터도 서버 조회 조건
      this.fetchBusinesses(1);
    },
  },
  mounted() {
    this.fetchBusinesses(1);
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
      this.newRows.unshift({
        businessName: "",
        registrationNumber: "",
        status: "",
        detailedAddress: "",
        processMthCd: "",
        isEditable: true,
      });
    },
    searchBusiness() { // 조회 버튼 : 조건이 바뀌므로 1페이지부터
      this.fetchBusinesses(1);
    },
    async fetchBusinesses(page) { // 사업자 검색 (서버 페이징 · 처리 방법 필터)
      try {
        const response = await this.$axios.get("/api/businesses", {
          params: {
            registrationNumber: this.registrationNumber,
            detailedAddress: this.detailedAddress,
            businessName: this.businessName,
            processMthCd: this.selectedWasteTreatment,
            page: page,
            size: this.itemsPerPage,
          },
        });
        this.businesses = response.data.items;
        this.totalBusinesses = response.data.total;
        this.currentPage = response.data.page;
      } catch (error) {
        console.error("API 호출 에러:", error.message);
        alert("데이터를 불러오는 중 오류가 발생했습니다.");
      }
    },
    changePage(page) { // 페이지 변경 메서드
      if (page > 0 && page <= this.totalPages && page !== this.currentPage) {
        this.fetchBusinesses(page);
      }
    },
    changeGroup(direction) { //이전, 다음 버튼에 대한 페이지 그룹 전환 메서드
      if (direction === -1 && this.currentGroupStart > 1) {
        this.fetchBusinesses(this.currentGroupStart - 1);
      } else if (direction === 1 && this.currentGroupEnd < this.totalPages) {
        this.fetchBusinesses(this.currentGroupEnd + 1);
      }
    },

    async seizrSttusBtn(business) { // 사업자 진위 확인 : 서버가 국세청 API 를 조회하고 결과를 반영
      try {
        const response = await this.$axios.post(
          `/api/businesses/${encodeURIComponent(business.registrationNumber)}/verify`
        );
        if (response.data.registered) {
          business.verificationStatus = response.data.verificationStatus;
          alert(`사업자 진위여부가 확인되었습니다. (${this.statusLabel(business.verificationStatus)})`);
        } else {
          alert('국세청에 등록되지 않은 사업자번호입니다.');
        }
      } catch (error) {
        console.error('진위 확인 에러:', error.message);
        alert(error.response?.data?.message || '상태 확인 중 오류가 발생했습니다.');
      }
    },
    statusLabel(code) {
      return this.verificationStatusMap[code] || "미확인";
    },

    async saveBusinesses() { // 새로운 저장 메서드
      const editableBusinesses = [...this.newRows];

      if (editableBusinesses.length === 0) {
        alert("저장할 사업장이 없습니다.");
        return;
      }

      for (const business of editableBusinesses) {
        try {
          await this.$axios.post("/api/businesses/waste", {
            businessName: business.businessName,
            registrationNumber: business.registrationNumber,
            detailedAddress: business.detailedAddress,
            processMthCd: business.processMthCd,
          });
          alert(`${business.businessName} 사업장 정보를 저장하였습니다.`);
          this.newRows = this.newRows.filter((row) => row !== business); // 저장된 행은 입력 목록에서 제거
        } catch (error) {
          if (error.response?.status === 404) {
            alert(`${business.businessName}은 폐기물 처리 사업장이 아닙니다\n사업장 정보를 정확히 입력해주세요.`);
          } else {
            console.error(`사업장 ${business.businessName} 저장 중 오류:`, error.message);
            alert("저장 중 오류가 발생했습니다.");
          }
        }
      }
      this.fetchBusinesses(this.currentPage); // 저장 결과 반영
    },

    async logout(){ // 로그아웃 
      if (confirm("로그아웃하시겠습니까?")) {
        try{
          await this.$axios.post('/api/members/logout');
          this.$root.clearSession();
          this.$router.push("/");
        } catch(error){
          console.error("관리자에게 문의하세요.");
        }
      }
    },
  },
};
</script>
