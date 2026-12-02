package com.parkjunhyung.IryeokFitAi.domain.resume.repository;

import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    // OSIV OFF에서는 트랜잭션 밖(컨트롤러·DTO 변환)에서 LAZY 컬렉션을 초기화할 수 없으므로 images를 함께 조회한다.
    @EntityGraph(attributePaths = "images")
    Optional<Resume> findWithImagesById(Long id);
}
