package com.deungdae.global.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

/**
 * 모든 엔티티가 상속하는 공통 필드: 생성 시각, 수정 시각.
 * 저장/수정할 때 AuditingEntityListener가 값을 자동으로 채운다.
 */
@Getter
@MappedSuperclass                                   // 테이블은 없고, 필드만 자식 엔티티에 물려줌
@EntityListeners(AuditingEntityListener.class)       // 저장/수정 이벤트를 감지해 시각 기록
public abstract class BaseEntity {

    @CreatedDate
    @Column(nullable = false, updatable = false)    // 처음 저장된 뒤로는 바뀌지 않음
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}