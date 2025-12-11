package com.example.excel_export.service.impl;

import com.example.excel_export.entity.User;
import com.example.excel_export.repository.UserRepository;
import com.example.excel_export.service.ExportDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service("userExportDataService")
public class UserExportDataServiceImpl implements ExportDataService<User> {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public List<User> findByConditions(Map<String, Object> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            return findAll();
        }
        
        String username = (String) conditions.get("username");
        String email = (String) conditions.get("email");
        String department = (String) conditions.get("department");
        
        return userRepository.findByConditions(username, email, department);
    }
    
    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }
    
    @Override
    public Class<User> getEntityClass() {
        return User.class;
    }
}