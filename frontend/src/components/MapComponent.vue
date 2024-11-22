<template>
    <div :class="['map-grid', { 'map-centered': !isDetailed }]">
        <div id="map" :style="mapStyle"></div>
    </div>
</template>   

<script>
export default {
    props: {
        businesses: Array,
        isDetailed: {
            type: Boolean,
            required: true,
        },
    },
    computed: {
        mapStyle() {
            return this.isDetailed
                ? { width: "100%", height: "600px" }
                : { width: "80%", height: "800px", margin: "0 auto" };
        },
        paginatedBusinesses() {
            console.log(this.businesses);
            const startIndex = (this.$store.state.currentPage - 1) * this.$store.state.itemsPerPage;
            const endIndex = startIndex + this.$store.state.itemsPerPage;
            return this.businesses.slice(startIndex, endIndex);
        },
    },
    // watch: {
    //     businesses: {
    //         handler(newVal) {
    //             console.log("businesses 데이터 변경됨:", newVal);
    //             this.addMarkers();
    //         },
    //         immediate: true, // 컴포넌트 마운트 시 즉시 실행
    //     },
    // },
    mounted() {
        console.log("받은 사업자 목록:", this.paginatedBusinesses); // MapComponent로 전달된 businesses 배열 확인
        if (window.kakao && window.kakao.maps) {
            window.kakao.maps.load(() => {
                this.loadMap(); // 카카오맵 로딩 후 loadMap 실행
            });
        } else {
            this.loadScript();
        }
    },
    methods: {
        loadMap() {
            const container = document.getElementById("map");
            const options = {
                center: new window.kakao.maps.LatLng(37.555246, 126.972292),
                level: 3,
            };
            this.map = new window.kakao.maps.Map(container, options);
            this.zoomControl = new window.kakao.maps.ZoomControl();
            this.map.addControl(this.zoomControl, window.kakao.maps.ControlPosition.BOTTOMLEFT);

            this.addMarkers();
        },
        loadScript() {
            const script = document.createElement("script");
            script.src =
            "//dapi.kakao.com/v2/maps/sdk.js?autoload=false&appkey=***REMOVED***&libraries=services";
            script.onload = () => window.kakao.maps.load(this.loadMap);
            document.head.appendChild(script);
        },
        addMarkers() {
            const geocoder = new window.kakao.maps.services.Geocoder();
            this.businesses.forEach(business => {
                if (business.detailedAddress) {
                    geocoder.addressSearch(business.detailedAddress, (result, status) => {
                    // 정상적으로 검색이 완료되면
                        if (status === window.kakao.maps.services.Status.OK) {
                            const coords = new window.kakao.maps.LatLng(result[0].y, result[0].x);

                            // 마커 추가
                            const marker = new window.kakao.maps.Marker({
                                map: this.map,
                                position: coords,
                            });

                            // 인포윈도우 생성
                            const infowindow = new window.kakao.maps.InfoWindow({
                                content: `<div style="padding:5px;">${business.businessName}</div>`,
                            });

                            // 마커 클릭 시 인포윈도우 열기
                            window.kakao.maps.event.addListener(marker, 'click', () => {
                                infowindow.open(this.map, marker);
                            });

                            // 마커 지도에 표시
                            marker.setMap(this.map);
                        }
                    });
                }
            });
        }
    },
  };
  </script>
  
  <style scoped>
  .map-grid {
    background-color: #fff;
    padding: 15px;
    border: 1px solid #ddd;
    min-height: 500px;
  }
  
  .map-centered {
    text-align: center;
  }
  
  #map {
    width: 100%;
    height: 100%;
  }
  </style>
  