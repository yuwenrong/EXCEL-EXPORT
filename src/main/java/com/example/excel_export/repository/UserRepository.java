package com.example.excel_export.repository;

import com.example.excel_export.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    @Query("SELECT u FROM User u WHERE " +
           "(:username IS NULL OR u.username LIKE %:username%) AND " +
           "(:email IS NULL OR u.email LIKE %:email%) AND " +
           "(:department IS NULL OR u.department LIKE %:department%)")
    List<User> findByConditions(@Param("username") String username, 
                                @Param("email") String email, 
                                @Param("department") String department);
}