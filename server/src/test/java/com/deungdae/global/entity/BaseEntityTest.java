package com.deungdae.global.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.JpaRepository;

import com.deungdae.TestcontainersConfiguration;
import com.deungdae.global.config.JpaAuditingConfig;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)  // 내장 DB로 바꾸지 말고 Testcontainers DB 사용
@Import({TestcontainersConfiguration.class, JpaAuditingConfig.class})
class BaseEntityTest {

    @Autowired
    SampleRepository sampleRepository;

    @Test
    @DisplayName("저장하면 생성 시각과 수정 시각이 자동으로 채워진다")
    void auditingFillsTimestamps() {
        SampleEntity saved = sampleRepository.saveAndFlush(new SampleEntity());

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }
}