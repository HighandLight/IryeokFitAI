package com.parkjunhyung.IryeokFitAi.domain.user.repository;

import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 없으면 null 반환 (Kotlin 버전의 User? 와 동일)
    User findByEmail(String email);
}
