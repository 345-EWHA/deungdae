package com.deungdae;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * 테스트 실행 시 Docker로 Postgres를 띄우고, Spring이 자동으로 그 DB에 접속하게 한다.
 * DB가 필요한 테스트 클래스에 @Import(TestcontainersConfiguration.class)를 붙여 쓴다.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection   // 컨테이너의 주소 및 계정을 Spring 설정에 자동으로 연결
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:17");   // 로컬 docker-compose와 같은 버전
    }
}