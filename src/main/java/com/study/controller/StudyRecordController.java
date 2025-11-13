package com.study.controller;

import com.study.model.Statistics;
import com.study.model.StudyRecord;
import com.study.model.User;
import com.study.service.StudyRecordService;
import com.study.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StudyRecordController {

    @Autowired
    private StudyRecordService service;

    @Autowired
    private UserService userService;

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private Integer getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        String username = auth.getName();
        User user = userService.findByUsername(username);
        return user != null ? user.getId() : null;
    }

    @GetMapping("/records")
    public ResponseEntity<List<StudyRecord>> getRecords(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String start_date,
            @RequestParam(required = false) String end_date) {
        try {
            Integer userId = getCurrentUserId();
            boolean admin = isAdmin();
            List<StudyRecord> records = service.getAllRecords(subject, start_date, end_date, userId, admin);
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/records")
    public ResponseEntity<?> createRecord(@RequestBody StudyRecord record) {
        try {
            Integer userId = getCurrentUserId();
            if (userId == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "用户未登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            record.setUserId(userId);
            StudyRecord created = service.createRecord(record);
            Map<String, Object> response = new HashMap<>();
            response.put("id", created.getId());
            response.put("message", "记录添加成功");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "添加记录失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/records/{id}")
    public ResponseEntity<?> updateRecord(@PathVariable Integer id, @RequestBody StudyRecord record) {
        try {
            Integer userId = getCurrentUserId();
            boolean admin = isAdmin();
            service.updateRecord(id, record, userId, admin);
            Map<String, String> response = new HashMap<>();
            response.put("message", "记录更新成功");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "更新记录失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/records/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable Integer id) {
        try {
            Integer userId = getCurrentUserId();
            boolean admin = isAdmin();
            service.deleteRecord(id, userId, admin);
            Map<String, String> response = new HashMap<>();
            response.put("message", "记录删除成功");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "删除记录失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<Statistics> getStatistics() {
        try {
            Integer userId = getCurrentUserId();
            boolean admin = isAdmin();
            Statistics stats = service.getStatistics(userId, admin);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<String>> getSubjects() {
        try {
            Integer userId = getCurrentUserId();
            boolean admin = isAdmin();
            List<String> subjects = service.getAllSubjects(userId, admin);
            return ResponseEntity.ok(subjects);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

