<template>
    <div :class="['map-grid', { 'map-centered': !isDetailed }]">
        <div id="map" :style="mapStyle"></div>
    </div>
</template>   

<script>
export default {
    props: {
        businesses: {
            type: Array,
            required: true,
        },
        isDetailed: {
            type: Boolean,
            required: true,
        },
    },
    data() {
        return {
            markers: [],
            map: null
        };
    },
    computed: {
        mapStyle() {
            return this.isDetailed
                ? { width: "100%", height: "600px" }
                : { width: "80%", height: "800px", margin: "0 auto" };
        },
    },  
    watch: {
        // paginatedBusinesses가 변경될 때마다 마커를 업데이트
        businesses: 'addMarkers',
    },
    mounted() {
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
            if (!window.kakao || !window.kakao.maps) return;
    
            // 기존 지도가 있으면 삭제
            if (this.map) {
                this.map.destroy();
            }
            const container = document.getElementById("map");
            const options = {
                center: new window.kakao.maps.LatLng(37.555246, 126.972292),
                level: 3,
            };
            this.map = new window.kakao.maps.Map(container, options);
            this.zoomControl = new window.kakao.maps.ZoomControl();
            this.map.addControl(this.zoomControl, window.kakao.maps.ControlPosition.BOTTOMLEFT);
            this.addMarkers(); // 마커 추가
        },
        loadScript() {
            const script = document.createElement("script");
            script.src =
            `//dapi.kakao.com/v2/maps/sdk.js?autoload=false&appkey=${process.env.VUE_APP_KAKAO_JS_KEY}&libraries=services`;
            script.onload = () => window.kakao.maps.load(this.loadMap);
            document.head.appendChild(script);
        },

        addMarkers() {
            if (!this.map || !this.businesses) return;
            // 기존 마커 삭제
            this.markers.forEach((marker) => marker.setMap(null));
            this.markers = [];

            const geocoder = new window.kakao.maps.services.Geocoder();
            this.businesses.forEach(business => {
                if (business.detailedAddress) {
                    geocoder.addressSearch(business.detailedAddress, (result, status) => {
                        if (status === window.kakao.maps.services.Status.OK) {
                            const coords = new window.kakao.maps.LatLng(result[0].y, result[0].x);
                            // 마커 이미지 및 상태 설정
                            const { markerImageSrc, businessSta } = this.getMarkerImageAndStatus(
                                business.verificationStatus
                            );

                            const markerImage = new window.kakao.maps.MarkerImage(
                                markerImageSrc,
                                new window.kakao.maps.Size(30, 30)
                            );

                            const marker = new window.kakao.maps.Marker({
                                map: this.map,
                                position: coords,
                                image: markerImage,
                            });

                            const infoWindow = this.createInfoWindow(
                                    business.businessName,
                                    businessSta
                                );

                            window.kakao.maps.event.addListener(marker, 'click', () => {
                                infoWindow.close();

                                infoWindow.open(this.map, marker);
    
                                // 이벤트 리스너 중복 등록 방지
                                
                                setTimeout(() => {
                                    const closeButton = document.getElementById("closeInfoWindow");
                                    if (closeButton) {
                                        closeButton.onclick = () => infoWindow.close();
                                    }
                                }, 0);
                            });


                            // Add marker to the map
                            marker.setMap(this.map);
                            this.markers.push(marker);  // 마커 배열에 마커 추가
                        }
                    });
                }
            });
        },
        getMarkerImageAndStatus(verificationStatus) {
            // 상태 코드에 따라 마커 이미지 및 사업자 상태 설정
            let markerImageSrc = "";
            let businessSta = "";

            switch (verificationStatus) {
                case "01":
                    markerImageSrc = require("@/assets/image/opening.png");
                    businessSta = "계속사업자";
                    break;
                case "02":
                    markerImageSrc = require("@/assets/image/closing.png");
                    businessSta = "휴업자";
                    break;
                case "03":
                    markerImageSrc = require("@/assets/image/closedDown.png");
                    businessSta = "폐업자";
                    break;
                default:
                    markerImageSrc = require("@/assets/image/opening.png");
                    businessSta = "미확인";
                    break;
            }

            return { markerImageSrc, businessSta };
        },
        createInfoWindow(businessName, businessSta) {
            // InfoWindow HTML 생성
            return new window.kakao.maps.InfoWindow({
                content: `
                    <div style="padding:5px;">
                        <p>사업장명 : ${businessName}</p>
                        <p>사업자 진위여부 : ${businessSta}</p>
                        <button id="closeInfoWindow" style="margin-top: 5px; padding: 5px 10px; background-color: #007bff; color: #fff; border: none; border-radius: 3px; cursor: pointer;">
                            확인
                        </button>
                    </div>`,
            });
        },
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
  