package com.example.excel_export.repository;

import com.example.excel_export.entity.ImportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ImportLogRepository extends JpaRepository<ImportLog, Long> {
    
    /**
     * 根据模板代码查询导入日志
     */
    List<ImportLog> findByTemplateCodeOrderByCreateTimeDesc(String templateCode);
    
    /**
     * 根据创建者查询导入日志
     */
    List<ImportLog> findByCreatedByOrderByCreateTimeDesc(String createdBy);
    
    /**
     * 根据导入状态查询导入日志
     */
    List<ImportLog> findByImportStatusOrderByCreateTimeDesc(String importStatus);
    
    /**
     * 查询指定时间范围内的导入日志
     */
    List<ImportLog> findByCreateTimeBetweenOrderByCreateTimeDesc(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查询指定用户的最近导入记录
     */
    List<ImportLog> findTop10ByCreatedByOrderByCreateTimeDesc(String createdBy);
    
    /**
     * 统计各状态的导入数量
     */
    List<Object[]> countByImportStatus();
}