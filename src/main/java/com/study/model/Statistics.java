package com.study.model;

import java.util.List;

public class Statistics {
    private Double totalDuration;
    private Integer totalCount;
    private List<SubjectStat> subjectStats;
    private List<DailyStat> dailyStats;

    public Statistics() {
    }

    public Statistics(Double totalDuration, Integer totalCount, 
                     List<SubjectStat> subjectStats, List<DailyStat> dailyStats) {
        this.totalDuration = totalDuration;
        this.totalCount = totalCount;
        this.subjectStats = subjectStats;
        this.dailyStats = dailyStats;
    }

    public Double getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(Double totalDuration) {
        this.totalDuration = totalDuration;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public List<SubjectStat> getSubjectStats() {
        return subjectStats;
    }

    public void setSubjectStats(List<SubjectStat> subjectStats) {
        this.subjectStats = subjectStats;
    }

    public List<DailyStat> getDailyStats() {
        return dailyStats;
    }

    public void setDailyStats(List<DailyStat> dailyStats) {
        this.dailyStats = dailyStats;
    }

    public static class SubjectStat {
        private String subject;
        private Double totalDuration;
        private Integer count;

        public SubjectStat() {
        }

        public SubjectStat(String subject, Double totalDuration, Integer count) {
            this.subject = subject;
            this.totalDuration = totalDuration;
            this.count = count;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public Double getTotalDuration() {
            return totalDuration;
        }

        public void setTotalDuration(Double totalDuration) {
            this.totalDuration = totalDuration;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }

    public static class DailyStat {
        private String date;
        private Double totalDuration;
        private Integer count;

        public DailyStat() {
        }

        public DailyStat(String date, Double totalDuration, Integer count) {
            this.date = date;
            this.totalDuration = totalDuration;
            this.count = count;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Double getTotalDuration() {
            return totalDuration;
        }

        public void setTotalDuration(Double totalDuration) {
            this.totalDuration = totalDuration;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }
}

