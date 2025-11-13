package com.study.service;

import com.study.model.Statistics;
import com.study.model.StudyRecord;
import com.study.repository.StudyRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudyRecordService {

    @Autowired
    private StudyRecordRepository repository;

    public List<StudyRecord> getAllRecords(String subject, String startDate, String endDate, Integer userId, boolean isAdmin) {
        // 管理员：userId为null时查看所有，有值时查看特定用户
        // 普通用户：userId已经是当前用户的ID（从Controller强制传入）
        // 直接使用传入的userId，Repository会根据是否为null来决定是否过滤
        return repository.findByFilters(subject, startDate, endDate, userId);
    }

    public StudyRecord getRecordById(Integer id) {
        return repository.findById(id);
    }

    public StudyRecord createRecord(StudyRecord record) {
        validateRecord(record);
        return repository.save(record);
    }

    public StudyRecord updateRecord(Integer id, StudyRecord record, Integer userId, boolean isAdmin) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("记录不存在");
        }
        
        StudyRecord existingRecord = repository.findById(id);
        
        // 权限检查：普通用户只能修改自己的记录
        if (!isAdmin && !existingRecord.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改此记录");
        }
        
        if (record.getSubject() != null) {
            existingRecord.setSubject(record.getSubject());
        }
        if (record.getDuration() != null) {
            validateDuration(record.getDuration());
            existingRecord.setDuration(record.getDuration());
        }
        if (record.getDate() != null) {
            existingRecord.setDate(record.getDate());
        }
        if (record.getNotes() != null) {
            existingRecord.setNotes(record.getNotes());
        }
        if (record.getPhotoPath() != null) {
            existingRecord.setPhotoPath(record.getPhotoPath());
        }
        
        repository.update(existingRecord);
        return existingRecord;
    }

    public void deleteRecord(Integer id, Integer userId, boolean isAdmin) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("记录不存在");
        }
        
        // 权限检查：普通用户只能删除自己的记录
        StudyRecord record = repository.findById(id);
        if (!isAdmin && !record.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此记录");
        }
        
        repository.deleteById(id);
    }

    public Statistics getStatistics(Integer userId, boolean isAdmin) {
        Statistics stats = new Statistics();
        Integer filterUserId = isAdmin ? null : userId;
        stats.setTotalDuration(Math.round(repository.getTotalDuration(filterUserId) * 100.0) / 100.0);
        stats.setTotalCount(repository.getTotalCount(filterUserId));
        stats.setSubjectStats(repository.getSubjectStats(filterUserId));
        // DailyStats暂时不按用户过滤，显示所有数据
        stats.setDailyStats(repository.getDailyStats());
        return stats;
    }

    public List<String> getAllSubjects(Integer userId, boolean isAdmin) {
        Integer filterUserId = isAdmin ? null : userId;
        return repository.findAllSubjects(filterUserId);
    }

    private void validateRecord(StudyRecord record) {
        if (record.getSubject() == null || record.getSubject().trim().isEmpty()) {
            throw new RuntimeException("科目不能为空");
        }
        if (record.getDuration() == null) {
            throw new RuntimeException("学习时长不能为空");
        }
        validateDuration(record.getDuration());
        if (record.getDate() == null || record.getDate().trim().isEmpty()) {
            throw new RuntimeException("学习日期不能为空");
        }
    }

    private void validateDuration(Double duration) {
        if (duration <= 0) {
            throw new RuntimeException("学习时长必须大于0");
        }
    }
}

