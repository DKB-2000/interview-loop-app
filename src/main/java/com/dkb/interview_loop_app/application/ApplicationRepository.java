package com.dkb.interview_loop_app.application;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("""                                                                                                                                                                                
          select a from Application a                                                                                                                                                       
          where a.user.id = :userId                                                                                                                                                         
            and (:result is null or a.result = :result)                                                                                                                                     
            and (:stageType is null or a.stageType = :stageType)                                                                                                                            
          """)
    Page<Application> search(@Param("userId") Long userId,
                             @Param("result") ApplicationResult result,
                             @Param("stageType") StageType stageType,
                             Pageable pageable);

    Optional<Application> findByIdAndUserId(Long id, Long userId);
}