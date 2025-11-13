package com.study.controller;

import com.study.model.StudyRecord;
import com.study.model.User;
import com.study.service.StudyRecordService;
import com.study.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class RecordManagementController {

    @Autowired
    private StudyRecordService studyRecordService;

    @Autowired
    private UserService userService;

    @GetMapping("/records")
    public String recordManagement(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String start_date,
            @RequestParam(required = false) String end_date,
            @RequestParam(required = false) Integer userId,
            Model model) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userService.findByUsername(username);
        
        // 管理员可以查看所有记录，普通用户只能查看自己的
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        // 如果管理员选择了特定用户，使用该用户ID；否则管理员看全部，普通用户看自己的
        Integer queryUserId;
        if (isAdmin) {
            // 管理员：如果选择了用户则查看该用户，否则查看所有（传null）
            queryUserId = userId; // 可能为null（查看所有）或具体用户ID
        } else {
            // 普通用户：强制使用自己的ID
            queryUserId = currentUser.getId();
        }
        
        List<StudyRecord> records = studyRecordService.getAllRecords(
            subject, start_date, end_date, 
            queryUserId, 
            isAdmin
        );
        
        List<User> users = null;
        if (isAdmin) {
            users = userService.getAllUsers();
        }
        
        model.addAttribute("records", records);
        model.addAttribute("users", users);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("selectedUserId", userId);
        
        return "admin/records";
    }
}

