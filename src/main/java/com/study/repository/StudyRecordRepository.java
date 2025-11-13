package com.study.repository;

import com.study.model.StudyRecord;
import com.study.model.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class StudyRecordRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<StudyRecord> rowMapper = new RowMapper<StudyRecord>() {
        @Override
        public StudyRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            StudyRecord record = new StudyRecord();
            record.setId(rs.getInt("id"));
            record.setSubject(rs.getString("subject"));
            record.setDuration(rs.getDouble("duration"));
            record.setDate(rs.getString("date"));
            record.setNotes(rs.getString("notes"));
            String photoPath = rs.getString("photo_path");
            record.setPhotoPath(photoPath != null ? photoPath : "");
            try {
                Integer userId = rs.getInt("user_id");
                record.setUserId(rs.wasNull() ? null : userId);
            } catch (SQLException e) {
                record.setUserId(null);
            }
            String createdAt = rs.getString("created_at");
            record.setCreatedAt(createdAt != null ? createdAt : "");
            return record;
        }
    };

    public List<StudyRecord> findAll() {
        String sql = "SELECT * FROM study_records ORDER BY date DESC, created_at DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public List<StudyRecord> findByUserId(Integer userId) {
        String sql = "SELECT * FROM study_records WHERE user_id = ? ORDER BY date DESC, created_at DESC";
        return jdbcTemplate.query(sql, new Object[]{userId}, rowMapper);
    }

    public List<StudyRecord> findByFilters(String subject, String startDate, String endDate, Integer userId) {
        StringBuilder sql = new StringBuilder("SELECT * FROM study_records WHERE 1=1");
        
        if (userId != null) {
            sql.append(" AND user_id = ?");
        }
        if (subject != null && !subject.isEmpty()) {
            sql.append(" AND subject = ?");
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND date >= ?");
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND date <= ?");
        }
        
        sql.append(" ORDER BY date DESC, created_at DESC");
        
        return jdbcTemplate.query(sql.toString(), 
            ps -> {
                int paramIndex = 1;
                if (userId != null) {
                    ps.setInt(paramIndex++, userId);
                }
                if (subject != null && !subject.isEmpty()) {
                    ps.setString(paramIndex++, subject);
                }
                if (startDate != null && !startDate.isEmpty()) {
                    ps.setString(paramIndex++, startDate);
                }
                if (endDate != null && !endDate.isEmpty()) {
                    ps.setString(paramIndex++, endDate);
                }
            },
            rowMapper);
    }

    public StudyRecord findById(Integer id) {
        String sql = "SELECT * FROM study_records WHERE id = ?";
        List<StudyRecord> records = jdbcTemplate.query(sql, new Object[]{id}, rowMapper);
        return records.isEmpty() ? null : records.get(0);
    }

    public StudyRecord save(StudyRecord record) {
        String sql = "INSERT INTO study_records (subject, duration, date, notes, photo_path, user_id, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, 
            record.getSubject(),
            record.getDuration(),
            record.getDate(),
            record.getNotes() != null ? record.getNotes() : "",
            record.getPhotoPath() != null ? record.getPhotoPath() : "",
            record.getUserId() != null ? record.getUserId() : 0,
            LocalDateTime.now().toString());
        
        // 获取插入的ID
        String getIdSql = "SELECT last_insert_rowid()";
        Integer id = jdbcTemplate.queryForObject(getIdSql, Integer.class);
        record.setId(id);
        return record;
    }

    public void update(StudyRecord record) {
        String sql = "UPDATE study_records SET subject = ?, duration = ?, date = ?, notes = ?, photo_path = ? WHERE id = ?";
        jdbcTemplate.update(sql,
            record.getSubject(),
            record.getDuration(),
            record.getDate(),
            record.getNotes() != null ? record.getNotes() : "",
            record.getPhotoPath() != null ? record.getPhotoPath() : "",
            record.getId());
    }

    public void deleteById(Integer id) {
        String sql = "DELETE FROM study_records WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM study_records WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, new Object[]{id}, Integer.class);
        return count != null && count > 0;
    }

    public Double getTotalDuration(Integer userId) {
        String sql = userId != null ? "SELECT SUM(duration) FROM study_records WHERE user_id = ?" : "SELECT SUM(duration) FROM study_records";
        Double total = userId != null ? 
            jdbcTemplate.queryForObject(sql, new Object[]{userId}, Double.class) :
            jdbcTemplate.queryForObject(sql, Double.class);
        return total != null ? total : 0.0;
    }

    public Integer getTotalCount(Integer userId) {
        String sql = userId != null ? "SELECT COUNT(*) FROM study_records WHERE user_id = ?" : "SELECT COUNT(*) FROM study_records";
        return userId != null ?
            jdbcTemplate.queryForObject(sql, new Object[]{userId}, Integer.class) :
            jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public List<Statistics.SubjectStat> getSubjectStats(Integer userId) {
        String sql = userId != null ?
            "SELECT subject, SUM(duration) as total_duration, COUNT(*) as count " +
            "FROM study_records WHERE user_id = ? " +
            "GROUP BY subject " +
            "ORDER BY total_duration DESC" :
            "SELECT subject, SUM(duration) as total_duration, COUNT(*) as count " +
            "FROM study_records " +
            "GROUP BY subject " +
            "ORDER BY total_duration DESC";
        
        if (userId != null) {
            return jdbcTemplate.query(sql, new Object[]{userId}, (rs, rowNum) -> {
                Statistics.SubjectStat stat = new Statistics.SubjectStat();
                stat.setSubject(rs.getString("subject"));
                stat.setTotalDuration(rs.getDouble("total_duration"));
                stat.setCount(rs.getInt("count"));
                return stat;
            });
        } else {
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                Statistics.SubjectStat stat = new Statistics.SubjectStat();
                stat.setSubject(rs.getString("subject"));
                stat.setTotalDuration(rs.getDouble("total_duration"));
                stat.setCount(rs.getInt("count"));
                return stat;
            });
        }
    }

    public List<Statistics.DailyStat> getDailyStats() {
        String sql = "SELECT date, SUM(duration) as total_duration, COUNT(*) as count " +
                "FROM study_records " +
                "WHERE date >= date('now', '-30 days') " +
                "GROUP BY date " +
                "ORDER BY date DESC";
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Statistics.DailyStat stat = new Statistics.DailyStat();
            stat.setDate(rs.getString("date"));
            stat.setTotalDuration(rs.getDouble("total_duration"));
            stat.setCount(rs.getInt("count"));
            return stat;
        });
    }

    public List<String> findAllSubjects(Integer userId) {
        String sql = userId != null ?
            "SELECT DISTINCT subject FROM study_records WHERE user_id = ? ORDER BY subject" :
            "SELECT DISTINCT subject FROM study_records ORDER BY subject";
        return userId != null ?
            jdbcTemplate.queryForList(sql, new Object[]{userId}, String.class) :
            jdbcTemplate.queryForList(sql, String.class);
    }
}

