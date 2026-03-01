package com.sajjad.fileprocessor.repository;

import com.sajjad.fileprocessor.model.QueryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QueryLogRepository extends JpaRepository<QueryLog, Long> {

    List<QueryLog> findByUserNameOrderByExecutedAtDesc(String userName);
}
