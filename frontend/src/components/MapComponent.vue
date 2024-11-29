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
                        if (status === window.kakao.maps.services.Status.OK) {
                            const coords = new window.kakao.maps.LatLng(result[0].y, result[0].x);
                            let markerImageSrc = '';
                            let businessSta = '';
                            switch (business.verificationStatus) {
                                case '01':
                                    markerImageSrc = require('@/assets/image/opening.png');
                                    businessSta = "계속사업자";
                                    break;
                                case '02':
                                    markerImageSrc = require('@/assets/image/closing.png');
                                    businessSta = "휴업자";
                                    break;
                                case '03':
                                    markerImageSrc = require('@/assets/image/closedDown.png');
                                    businessSta = "폐업자";
                                    break;
                                default:
                                    markerImageSrc = require('@/assets/image/opening.png'); 
                                    break;
                            }
                            const markerImage = new window.kakao.maps.MarkerImage(markerImageSrc, new window.kakao.maps.Size(30, 30));

                            const marker = new window.kakao.maps.Marker({
                                map: this.map,
                                position: coords,
                                image: markerImage,
                            });
                            const infowindow = new window.kakao.maps.InfoWindow({
                                content: `<div style="padding:5px;">
                                                <p>사업장명 : ${business.businessName}</p>
                                                <p>사업자 진위여부 :  ${businessSta}</p>
                                                <button id="closeInfoWindow" style="margin-top: 5px; padding: 5px 10px; background-color: #007bff; color: #fff; border: none; border-radius: 3px; cursor: pointer;">확인</button>
                                            </div>`,
                            });

                            window.kakao.maps.event.addListener(marker, 'click', () => {
                                infowindow.open(this.map, marker);
                                setTimeout(() => {
                                    const closeButton = document.getElementById("closeInfoWindow");
                                    if (closeButton) {
                                        closeButton.onclick = () => infowindow.close();
                                    }
                                }, 0);
                            });

                            // Add marker to the map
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
  