package com.deungdae.global.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** BaseEntity 동작 확인용 테스트 전용 엔티티 (src/test에만 있어 실제 DB에는 생기지 않음) */
@Entity
class SampleEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
}