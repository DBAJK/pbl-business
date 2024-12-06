const axios = require('axios');
const schedule = require('node-schedule');

// Mock 데이터 저장소
let businesses = [];

async function getBusinessesFromAPI() {
    try {
        const response = await axios.get('http://localhost:8787/business/getRegistNum'); // Java API URL
        businesses = response.data;
        // 상위 10개의 데이터를 가져옴
        // const top10Businesses = businesses.slice(0, 10);

        // // 가져온 데이터 출력
        // top10Businesses.forEach((business, index) => {
        //     console.log(`Business ${index + 1}:`, business);
        // });
    } catch (error) {
        console.error('Java API 호출 중 오류:', error.message);
    }
}

// 사업자 상태 업데이트 함수
async function updateBusinessStatus() {
    try {
        // 사업자 번호 배열 생성
        const b_no_array = businesses.map((b) => b.registrationNumber);
        // API 호출
        for (const b_no of b_no_array) {
            try {
                // API 호출
                const response = await axios.post(
                    'https://api.odcloud.kr/api/nts-businessman/v1/status?serviceKey=***REMOVED***',
                    { b_no: [b_no] }, // 단일 번호를 배열로 전달
                    {
                        headers: {
                            'Content-Type': 'application/json',
                        },
                        responseType: 'json',
                    }
                );

                const businessData = response.data.data?.[0];
                const verificationStatus = businessData.b_stt_cd;
                const registrationNumber = businessData.b_no;

                // axios를 직접 사용
                console.log(`사업자 번호 ${registrationNumber}의 상태: ${verificationStatus}`);
                await axios.post('http://localhost:8787/business/bSttCdUp', { verificationStatus, registrationNumber });
            } catch (innerError) {
                console.error(`사업자 번호 ${b_no} 처리 중 오류:`, innerError.message);
            }
        }
    } catch (error) {
        console.error('사업자 상태 업데이트 중 오류:', error.message);
    }
}

(async () => {
    console.log('6:00 AM 사업자 상태 업데이트 실행...');
    // 매일 오전 6시에 작업 실행
    schedule.scheduleJob('0 6 * * *', async () => {
        console.log('Running scheduled task...');
        await getBusinessesFromAPI();
        await updateBusinessStatus();
        console.log('사업자 상태 업데이트 작업이 완료되었습니다.');
    });
})();

