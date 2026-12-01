package com.business.backend;

import com.business.backend.business.Business;
import com.business.backend.business.BusinessMapper;
import com.business.backend.business.BusinessSearchCondition;
import com.business.backend.business.WasteRegisterRequest;
import com.business.backend.mail.MailMapper;
import com.business.backend.mail.MailRequest;
import com.business.backend.member.Member;
import com.business.backend.member.MemberMapper;
import com.business.backend.member.MemberSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;

import javax.sql.DataSource;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 매퍼 XML 을 실제 PostgreSQL 에 실행해 SQL · 결과 매핑 · 파라미터 바인딩을 검증한다.
 * TEST_DB_URL 이 있을 때만 실행 (CI 는 PostgreSQL 서비스 컨테이너 사용). 각 테스트는 롤백된다.
 */
@MybatisTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = ".+")
@TestPropertySource(properties = {
        "spring.datasource.url=${TEST_DB_URL}",
        "spring.datasource.username=${TEST_DB_USERNAME:postgres}",
        "spring.datasource.password=${TEST_DB_PASSWORD:postgres}",
        "mybatis.config-location=classpath:mybatis/mybatis-config.xml",
        "mybatis.mapper-locations=classpath:mapper/**/*.xml"
})
@Sql(scripts = "classpath:db/schema.sql")
class MapperIntegrationTest {

    @Autowired
    private MemberMapper memberMapper;
    @Autowired
    private BusinessMapper businessMapper;
    @Autowired
    private MailMapper mailMapper;
    @Autowired
    private DataSource dataSource;

    private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        jdbc = new JdbcTemplate(dataSource);
        jdbc.update("INSERT INTO businesses (business_name, registration_number, detailed_address) VALUES "
                + "('가나환경', '1110000001', '서울특별시 중구 세종대로 110'), "
                + "('다라자원', '1110000002', '부산광역시 연제구 중앙대로 1001'), "
                + "('마바소각', '1110000003', '대전광역시 서구 둔산로 100')");
    }

    @Test
    void 회원_가입_조회_승인() {
        Member member = new Member();
        member.setUserId("it-user");
        member.setPassword("$2a$10$hash");
        member.setUserName("홍길동");
        member.setEmail("it@example.com");
        member.setRole("사용자");
        member.setApproved(false);
        memberMapper.insert(member);

        Member found = memberMapper.findByUserId("it-user");
        assertThat(found.getUserSeq()).isPositive();
        assertThat(found.getUserName()).isEqualTo("홍길동");
        assertThat(found.isApproved()).isFalse();
        assertThat(memberMapper.existsByUserId("it-user")).isTrue();
        assertThat(memberMapper.existsByUserId("nobody")).isFalse();

        assertThat(memberMapper.updateApproval("it-user", true)).isEqualTo(1);
        assertThat(memberMapper.updatePassword("it-user", "$2a$10$other")).isEqualTo(1);
        List<MemberSummary> all = memberMapper.findAll();
        assertThat(all).anySatisfy(m -> {
            assertThat(m.getUserId()).isEqualTo("it-user");
            assertThat(m.isApproved()).isTrue();
        });
    }

    @Test
    void 사업장_검색_페이징_필터() {
        Integer businessId = businessMapper.findBusinessId("마바소각", "1110000003", "둔산로");
        assertThat(businessId).isNotNull();
        assertThat(businessMapper.findBusinessId("없는사업장", "0000000000", "어딘가")).isNull();

        // record 파라미터(#{request.xxx}) 바인딩
        businessMapper.insertWaste(businessId,
                new WasteRegisterRequest("마바소각", "1110000003", "대전광역시 서구 둔산로 100", "301001"));

        BusinessSearchCondition byProcess = new BusinessSearchCondition();
        byProcess.setRegistrationNumber("111000");
        byProcess.setProcessMthCd("301001");
        List<Business> incineration = businessMapper.search(byProcess);
        assertThat(incineration).extracting(Business::getBusinessName).containsExactly("마바소각");
        assertThat(incineration.get(0).getProcessMthCd()).isEqualTo("301001");
        assertThat(businessMapper.count(byProcess)).isEqualTo(1);

        BusinessSearchCondition page2 = new BusinessSearchCondition();
        page2.setRegistrationNumber("111000");
        page2.setPage(2);
        page2.setSize(2);
        assertThat(businessMapper.count(page2)).isEqualTo(3);
        assertThat(businessMapper.search(page2)).extracting(Business::getBusinessName).containsExactly("마바소각");
    }

    @Test
    void 진위_상태_반영과_호출_이력() {
        assertThat(businessMapper.findAllRegistrationNumbers()).contains("1110000001", "1110000002", "1110000003");
        assertThat(businessMapper.updateVerificationStatus("1110000001", "01")).isEqualTo(1);

        BusinessSearchCondition condition = new BusinessSearchCondition();
        condition.setRegistrationNumber("1110000001");
        assertThat(businessMapper.search(condition).get(0).getVerificationStatus()).isEqualTo("01");

        // 일일 배치 실행분은 사용자 없이 저장
        assertThat(businessMapper.insertApiLog(null, "1110000001", "{\"b_no\":\"1110000001\"}", "01")).isEqualTo(1);
    }

    @Test
    void 메일_발송_이력() {
        Member member = new Member();
        member.setUserId("mail-user");
        member.setPassword("$2a$10$hash");
        member.setUserName("보낸이");
        member.setEmail("from@example.com");
        member.setRole("사용자");
        memberMapper.insert(member);
        int userSeq = memberMapper.findByUserId("mail-user").getUserSeq();

        assertThat(mailMapper.insertEmail(userSeq, new MailRequest("to@example.com", "제목", "본문"))).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM emails WHERE user_seq = ?", Integer.class, userSeq)).isEqualTo(1);
    }
}
