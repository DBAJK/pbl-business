<template>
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
      <div v-if="sessionInfo && sessionInfo.role == '관리자'" class="adFunc">
        <a @click="goUserInfoForm">회원 정보</a>
      </div>
    </div>

    <!-- 사업자 정보 그리드 (상세 화면일 때만 표시) -->
    <div v-if="isDetailed" class="info-grid">
      <h1>사업자 정보</h1>
      <div>
        <label>폐기물 처리 방법 선택:</label>
        <button @click="goEmailForm">이메일</button>
        <a @click="upCmpy">사업장 추가</a>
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
              >
                상태 확인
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
    <div>
      <button @click="prevPage" :disabled="currentPage === 1">Previous</button>
      <button @click="nextPage" :disabled="currentPage === totalPages">Next</button>
      <MapComponent :businesses="paginatedBusinesses" :isDetailed="true" />
    </div>
  </div>
</template>

<script>
import { mapState } from "vuex";
import MapComponent from "@/components/MapComponent.vue";

export default {
  components: {
    MapComponent,
  },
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
    };
  },
  computed: {
    ...mapState({
      sessionInfo: (state) => state.sessionInfo,
    }),
    totalBusinesses() {
      return this.filteredBusinesses.length;
    },
    paginatedBusinesses() {
      const startIndex = (this.currentPage - 1) * this.itemsPerPage;
      const endIndex = startIndex + this.itemsPerPage;
      return this.filteredBusinesses.slice(startIndex, endIndex);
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
    // {
    //   this.paginatedBusinesses = this.businesses.slice(
    //     (this.currentPage - 1) * this.itemsPerPage,
    //     this.currentPage * this.itemsPerPage
    //   );
    // }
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
    upCmpy() {
      this.filteredBusinesses.unshift({
        businessName: "",
        registrationNumber: "",
        status: "",
        detailedAddress: "",
        processMthCd: "",
        isEditable: true,
      });
    },
    async searchBusiness() {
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
    changePage(page) {
      if (page > 0 && page <= this.totalPages) {
        this.currentPage = page;
      }
    },
    changeGroup(direction) {
      if (direction === -1 && this.currentGroupStart > 1) {
        this.currentPage = this.currentGroupStart - 1;
      } else if (direction === 1 && this.currentGroupEnd < this.totalPages) {
        this.currentPage = this.currentGroupEnd + 1;
      }
    },
    async seizrSttusBtn(registrationNumber) {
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

        const verificationStatus = businessData.b_stt_cd;
        if (verificationStatus) {
          // Spring 컨트롤러로 전달
          await this.$axios.post('/business/bSttCdUp', { verificationStatus, registrationNumber });
          alert('사업자 진위여부가 확인되었습니다!');
        }
      } catch (error) {
        console.error('API 호출 에러:', error.message);
        alert('상태 확인 중 오류가 발생했습니다.');
      }
    },
    // 새로운 저장 메서드
    async saveBusinesses() {
      if (this.filteredBusinesses.length === 0) {
        alert("저장할 사업장이 없습니다.");
        return;
      } 

      try {
        // const payload = this.filteredBusinesses.filter((business) => business.isEditable).map((business) => ({
        //   businessName: filteredBusinesses.business.businessName
        //   business.businessName,
        //   registrationNumber: business.registrationNumber,
        //   detailedAddress: business.detailedAddress,
        //   processMthCd: business.processMthCd,
        // }));
        // console.log("Payload to send:", JSON.stringify(payload));

        const response = await this.$axios.post("/business/insertBusinessWste",  {
          businessName: filteredBusinesses.business.businessName,
          // business.businessName,
          registrationNumber: filteredBusinesses.business.registrationNumber,
          detailedAddress: filteredBusinesses.business.detailedAddress,
          processMthCd: filteredBusinesses.business.processMthCd,
        });
        console.log(response.data);
        if (response.data.success) {
          alert("사업장이 성공적으로 저장되었습니다!");
          // 저장된 후, 비편집 상태로 전환
          this.filteredBusinesses = this.filteredBusinesses.map((business) => ({
            ...business,
            isEditable: false,
          }));
        } else {
          alert("저장에 실패했습니다.");
        }
      } catch (error) {
        console.error("저장 중 오류:", error.message);
        alert("사업장 저장 중 오류가 발생했습니다.");
      }
    },
    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage += 1;
      }
    },
    prevPage() {
      if (this.currentPage > 1) {
        this.currentPage -= 1;
      }
    },
  },
};
</script>
