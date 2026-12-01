package com.business.backend.config;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

/**
 * 도메인 패키지(member · business · mail)의 @Mapper 인터페이스를 등록한다.
 * 매퍼 XML 은 resources/mapper 아래 도메인별 파일로 둔다.
 */
@Configuration
@MapperScan(basePackages = "com.business.backend", annotationClass = Mapper.class)
public class MybatisConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

        SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setMapperLocations(resolver.getResources("classpath:mapper/**/*.xml"));
        factory.setConfigLocation(resolver.getResource("classpath:mybatis/mybatis-config.xml"));
        return factory.getObject();
    }
}
