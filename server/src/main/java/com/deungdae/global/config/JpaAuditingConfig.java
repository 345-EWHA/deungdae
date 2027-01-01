package com.deungdae.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * @CreatedDate, @LastModifiedDate가 동작하도록 JPA Auditing을 켠다.
 * ServerApplication에 직접 붙이지 않고 따로 둔 이유:
 * 컨트롤러만 띄우는 @WebMvcTest에서 JPA 설정 때문에 테스트가 깨지는 것을 막기 위해.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
