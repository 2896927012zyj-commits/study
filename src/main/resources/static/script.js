// 设置默认日期为今天
document.getElementById('date').valueAsDate = new Date();

// 页面加载时初始化
document.addEventListener('DOMContentLoaded', function() {
    loadRecords();
    loadStatistics();
    loadSubjects();
    
    // 照片预览
    document.getElementById('photo').addEventListener('change', function(e) {
        const file = e.target.files[0];
        if (file) {
            const reader = new FileReader();
            reader.onload = function(e) {
                document.getElementById('previewImg').src = e.target.result;
                document.getElementById('photoPreview').style.display = 'block';
            };
            reader.readAsDataURL(file);
        } else {
            document.getElementById('photoPreview').style.display = 'none';
        }
    });
    
    // 表单提交事件
    document.getElementById('recordForm').addEventListener('submit', function(e) {
        e.preventDefault();
        addRecord();
    });
    
    // 编辑表单提交事件
    document.getElementById('editForm').addEventListener('submit', function(e) {
        e.preventDefault();
        updateRecord();
    });
});

// 加载所有记录
async function loadRecords() {
    try {
        const response = await fetch('/api/records');
        const records = await response.json();
        displayRecords(records);
    } catch (error) {
        console.error('加载记录失败:', error);
        alert('加载记录失败，请刷新页面重试');
    }
}

// 检查是否为管理员
function isAdmin() {
    // 从全局变量获取（由Thymeleaf设置）
    return typeof window.userIsAdmin !== 'undefined' && window.userIsAdmin === true;
}

// 显示记录列表
function displayRecords(records) {
    const recordsList = document.getElementById('recordsList');
    const userIsAdmin = isAdmin();
    
    if (records.length === 0) {
        recordsList.innerHTML = '<p style="text-align: center; color: #999; padding: 20px;">暂无学习记录</p>';
        return;
    }
    
    recordsList.innerHTML = records.map(record => `
        <div class="record-item">
            <div class="record-header">
                <div class="record-subject">${escapeHtml(record.subject)}</div>
                <div class="record-actions">
                    ${userIsAdmin ? `
                        <button class="btn btn-edit" onclick="openEditModal(${record.id})">编辑</button>
                        <button class="btn btn-danger" onclick="deleteRecord(${record.id})">删除</button>
                    ` : ''}
                    <button class="btn btn-info" onclick="openPreviewModal(${record.id})">预览</button>
                </div>
            </div>
            <div class="record-details">
                <div class="record-detail">
                    <div class="record-detail-label">学习时长</div>
                    <div class="record-detail-value">${record.duration} 小时</div>
                </div>
                <div class="record-detail">
                    <div class="record-detail-label">学习日期</div>
                    <div class="record-detail-value">${formatDate(record.date)}</div>
                </div>
                <div class="record-detail">
                    <div class="record-detail-label">记录时间</div>
                    <div class="record-detail-value">${formatDateTime(record.createdAt || record.created_at)}</div>
                </div>
            </div>
            ${record.notes ? `<div class="record-notes">${escapeHtml(record.notes)}</div>` : ''}
            ${record.photoPath ? `<div class="record-photo" style="margin-top: 10px;"><img src="${record.photoPath}" alt="学习照片" style="max-width: 100%; border-radius: 8px; cursor: pointer;" onclick="window.open('${record.photoPath}', '_blank')"></div>` : ''}
        </div>
    `).join('');
}

// 添加记录
async function addRecord() {
    const form = document.getElementById('recordForm');
    const photoFile = document.getElementById('photo').files[0];
    
    let photoPath = null;
    
    // 如果有照片，先上传照片
    if (photoFile) {
        try {
            const uploadFormData = new FormData();
            uploadFormData.append('file', photoFile);
            
            const uploadResponse = await fetch('/api/upload', {
                method: 'POST',
                body: uploadFormData
            });
            
            const uploadResult = await uploadResponse.json();
            
            if (uploadResponse.ok) {
                photoPath = uploadResult.path;
            } else {
                alert(uploadResult.error || '照片上传失败');
                return;
            }
        } catch (error) {
            console.error('照片上传失败:', error);
            alert('照片上传失败，请重试');
            return;
        }
    }
    
    const formData = {
        subject: document.getElementById('subject').value.trim(),
        duration: parseFloat(document.getElementById('duration').value),
        date: document.getElementById('date').value,
        notes: document.getElementById('notes').value.trim(),
        photoPath: photoPath
    };
    
    if (!formData.subject || !formData.duration || !formData.date) {
        alert('请填写所有必填字段');
        return;
    }
    
    try {
        const response = await fetch('/api/records', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(formData)
        });
        
        const result = await response.json();
        
        if (response.ok) {
            alert('记录添加成功！');
            form.reset();
            document.getElementById('date').valueAsDate = new Date();
            document.getElementById('photoPreview').style.display = 'none';
            loadRecords();
            loadStatistics();
            loadSubjects();
        } else {
            alert(result.error || '添加记录失败');
        }
    } catch (error) {
        console.error('添加记录失败:', error);
        alert('添加记录失败，请重试');
    }
}

// 删除记录
async function deleteRecord(id) {
    if (!confirm('确定要删除这条记录吗？')) {
        return;
    }
    
    try {
        const response = await fetch(`/api/records/${id}`, {
            method: 'DELETE'
        });
        
        const result = await response.json();
        
        if (response.ok) {
            alert('记录删除成功！');
            loadRecords();
            loadStatistics();
        } else {
            alert(result.error || '删除记录失败');
        }
    } catch (error) {
        console.error('删除记录失败:', error);
        alert('删除记录失败，请重试');
    }
}

// 打开编辑模态框
async function openEditModal(id) {
    try {
        const response = await fetch('/api/records');
        const records = await response.json();
        const record = records.find(r => r.id === id);
        
        if (!record) {
            alert('记录不存在');
            return;
        }
        
        document.getElementById('editId').value = record.id;
        document.getElementById('editSubject').value = record.subject;
        document.getElementById('editDuration').value = record.duration;
        document.getElementById('editDate').value = record.date;
        document.getElementById('editNotes').value = record.notes || '';
        
        // 显示现有照片
        const previewDiv = document.getElementById('editPhotoPreview');
        if (record.photoPath) {
            previewDiv.innerHTML = `<div style="margin-top: 10px;"><img src="${record.photoPath}" alt="当前照片" style="max-width: 200px; max-height: 200px; border-radius: 8px;"><br><small>当前照片（上传新照片将替换）</small></div>`;
        } else {
            previewDiv.innerHTML = '';
        }
        
        document.getElementById('editModal').style.display = 'block';
    } catch (error) {
        console.error('加载记录失败:', error);
        alert('加载记录失败');
    }
}

// 关闭编辑模态框
function closeEditModal() {
    document.getElementById('editModal').style.display = 'none';
    document.getElementById('editPhoto').value = '';
    document.getElementById('editPhotoPreview').innerHTML = '';
}

// 更新记录
async function updateRecord() {
    const id = document.getElementById('editId').value;
    const photoFile = document.getElementById('editPhoto').files[0];
    
    // 获取当前记录以保留现有照片路径
    const response = await fetch('/api/records');
    const records = await response.json();
    const currentRecord = records.find(r => r.id == id);
    let photoPath = currentRecord ? currentRecord.photoPath : null;
    
    // 如果有新照片，先上传照片
    if (photoFile) {
        try {
            const uploadFormData = new FormData();
            uploadFormData.append('file', photoFile);
            
            const uploadResponse = await fetch('/api/upload', {
                method: 'POST',
                body: uploadFormData
            });
            
            const uploadResult = await uploadResponse.json();
            
            if (uploadResponse.ok) {
                photoPath = uploadResult.path;
            } else {
                alert(uploadResult.error || '照片上传失败');
                return;
            }
        } catch (error) {
            console.error('照片上传失败:', error);
            alert('照片上传失败，请重试');
            return;
        }
    }
    
    const formData = {
        subject: document.getElementById('editSubject').value.trim(),
        duration: parseFloat(document.getElementById('editDuration').value),
        date: document.getElementById('editDate').value,
        notes: document.getElementById('editNotes').value.trim(),
        photoPath: photoPath
    };
    
    if (!formData.subject || !formData.duration || !formData.date) {
        alert('请填写所有必填字段');
        return;
    }
    
    try {
        const response = await fetch(`/api/records/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(formData)
        });
        
        const result = await response.json();
        
        if (response.ok) {
            alert('记录更新成功！');
            closeEditModal();
            loadRecords();
            loadStatistics();
        } else {
            alert(result.error || '更新记录失败');
        }
    } catch (error) {
        console.error('更新记录失败:', error);
        alert('更新记录失败，请重试');
    }
}

// 加载统计信息
async function loadStatistics() {
    try {
        const response = await fetch('/api/statistics');
        const stats = await response.json();
        
        // 兼容Java的驼峰命名和下划线命名
        const totalDuration = stats.totalDuration || stats.total_duration || 0;
        const totalCount = stats.totalCount || stats.total_count || 0;
        const subjectStats = stats.subjectStats || stats.subject_stats || [];
        
        document.getElementById('totalDuration').textContent = totalDuration.toFixed(2);
        document.getElementById('totalCount').textContent = totalCount;
        
        // 显示科目统计
        const subjectStatsDiv = document.getElementById('subjectStats');
        if (subjectStats.length > 0) {
            subjectStatsDiv.innerHTML = '<h3 style="margin-bottom: 10px; color: #667eea;">各科目学习时长</h3>' +
                subjectStats.map(stat => {
                    const duration = stat.totalDuration || stat.total_duration || 0;
                    const count = stat.count || 0;
                    return `
                        <div class="subject-stat-item">
                            <span><strong>${escapeHtml(stat.subject)}</strong></span>
                            <span>${duration.toFixed(2)} 小时 (${count} 条记录)</span>
                        </div>
                    `;
                }).join('');
        } else {
            subjectStatsDiv.innerHTML = '<p style="color: #999; text-align: center;">暂无统计数据</p>';
        }
    } catch (error) {
        console.error('加载统计信息失败:', error);
    }
}

// 加载科目列表
async function loadSubjects() {
    try {
        const response = await fetch('/api/subjects');
        const subjects = await response.json();
        
        const filterSubject = document.getElementById('filterSubject');
        filterSubject.innerHTML = '<option value="">全部科目</option>' +
            subjects.map(subject => `<option value="${escapeHtml(subject)}">${escapeHtml(subject)}</option>`).join('');
    } catch (error) {
        console.error('加载科目列表失败:', error);
    }
}

// 筛选记录
async function filterRecords() {
    const subject = document.getElementById('filterSubject').value;
    const startDate = document.getElementById('filterStartDate').value;
    const endDate = document.getElementById('filterEndDate').value;
    
    const params = new URLSearchParams();
    if (subject) params.append('subject', subject);
    if (startDate) params.append('start_date', startDate);
    if (endDate) params.append('end_date', endDate);
    
    try {
        const response = await fetch(`/api/records?${params.toString()}`);
        const records = await response.json();
        displayRecords(records);
    } catch (error) {
        console.error('筛选记录失败:', error);
        alert('筛选失败，请重试');
    }
}

// 重置筛选
function resetFilter() {
    document.getElementById('filterSubject').value = '';
    document.getElementById('filterStartDate').value = '';
    document.getElementById('filterEndDate').value = '';
    loadRecords();
}

// 工具函数：格式化日期
function formatDate(dateString) {
    const date = new Date(dateString + 'T00:00:00');
    return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    });
}

// 工具函数：格式化日期时间
function formatDateTime(dateTimeString) {
    if (!dateTimeString) return '';
    const date = new Date(dateTimeString);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// 工具函数：转义HTML
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// 打开预览模态框
async function openPreviewModal(id) {
    try {
        const response = await fetch('/api/records');
        const records = await response.json();
        const record = records.find(r => r.id === id);
        
        if (!record) {
            alert('记录不存在');
            return;
        }
        
        const previewContent = document.getElementById('previewContent');
        previewContent.innerHTML = `
            <div style="margin-bottom: 15px;">
                <strong>科目：</strong> ${escapeHtml(record.subject)}
            </div>
            <div style="margin-bottom: 15px;">
                <strong>学习时长：</strong> ${record.duration} 小时
            </div>
            <div style="margin-bottom: 15px;">
                <strong>学习日期：</strong> ${formatDate(record.date)}
            </div>
            <div style="margin-bottom: 15px;">
                <strong>记录时间：</strong> ${formatDateTime(record.createdAt || record.created_at)}
            </div>
            ${record.notes ? `
                <div style="margin-bottom: 15px;">
                    <strong>备注：</strong><br>
                    <div style="margin-top: 5px; padding: 10px; background: #f5f5f5; border-radius: 5px; white-space: pre-wrap;">${escapeHtml(record.notes)}</div>
                </div>
            ` : ''}
            ${record.photoPath ? `
                <div style="margin-bottom: 15px;">
                    <strong>照片：</strong><br>
                    <img src="${record.photoPath}" alt="学习照片" style="max-width: 100%; margin-top: 10px; border-radius: 8px; cursor: pointer;" onclick="window.open('${record.photoPath}', '_blank')">
                </div>
            ` : '<div style="margin-bottom: 15px;"><strong>照片：</strong> 无</div>'}
        `;
        
        document.getElementById('previewModal').style.display = 'block';
    } catch (error) {
        console.error('加载记录失败:', error);
        alert('加载记录失败');
    }
}

// 关闭预览模态框
function closePreviewModal() {
    document.getElementById('previewModal').style.display = 'none';
}

// 点击模态框外部关闭
window.onclick = function(event) {
    const editModal = document.getElementById('editModal');
    const previewModal = document.getElementById('previewModal');
    if (event.target === editModal) {
        closeEditModal();
    }
    if (event.target === previewModal) {
        closePreviewModal();
    }
}

