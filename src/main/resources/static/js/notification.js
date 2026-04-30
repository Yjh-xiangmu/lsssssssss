/**
 * 消息通知组件
 * 提供铃铛图标 + 未读角标 + 下拉面板功能
 * 依赖 auth.js
 */

let notificationPanelVisible = false;
let notificationUnreadCount = 0;
let notificationPollingTimer = null;

/**
 * 初始化通知轮询（每 30 秒获取未读数）
 */
function initNotificationPolling() {
    loadUnreadCount();
    if (notificationPollingTimer) clearInterval(notificationPollingTimer);
    notificationPollingTimer = setInterval(loadUnreadCount, 30000);
}

/**
 * 获取未读消息数
 */
async function loadUnreadCount() {
    try {
        const res = await authFetch('/api/notification/unread-count');
        const data = await res.json();
        if (data.code === 200) {
            notificationUnreadCount = data.data.unreadCount || 0;
            updateNotificationBadge();
        }
    } catch (e) {
        // 静默失败
    }
}

/**
 * 更新铃铛角标数字
 */
function updateNotificationBadge() {
    const badge = document.getElementById('notificationBadge');
    if (badge) {
        badge.textContent = notificationUnreadCount > 99 ? '99+' : notificationUnreadCount;
        badge.style.display = notificationUnreadCount > 0 ? 'flex' : 'none';
    }
}

/**
 * 切换通知面板显示/隐藏
 */
async function toggleNotificationPanel() {
    const panel = document.getElementById('notificationPanel');
    if (!panel) return;

    notificationPanelVisible = !notificationPanelVisible;
    panel.style.display = notificationPanelVisible ? 'block' : 'none';

    if (notificationPanelVisible) {
        await loadNotificationList();
    }
}

/**
 * 加载消息列表
 */
async function loadNotificationList() {
    const listEl = document.getElementById('notificationList');
    if (!listEl) return;

    listEl.innerHTML = '<div style="text-align:center;padding:20px;color:#999;">加载中...</div>';

    try {
        const res = await authFetch('/api/notification/list?pageNum=1&pageSize=20');
        const data = await res.json();
        if (data.code === 200) {
            const records = data.data.records || [];
            if (records.length === 0) {
                listEl.innerHTML = '<div style="text-align:center;padding:20px;color:#999;">暂无消息</div>';
                return;
            }
            listEl.innerHTML = records.map(n => renderNotificationItem(n)).join('');
        }
    } catch (e) {
        listEl.innerHTML = '<div style="text-align:center;padding:20px;color:#f00;">加载失败</div>';
    }
}

/**
 * 渲染单条通知
 */
function renderNotificationItem(n) {
    const typeIcons = {
        'ENROLL_RESULT': '📋',
        'HOURS_SETTLED': '⏱️',
        'MAKEUP_RESULT': '📝',
        'EXCHANGE_SHIPPED': '📦',
        'ACTIVITY_CANCELLED': '❌',
        'NEW_ENROLLMENT': '👤',
        'NEW_MAKEUP': '📋',
        'ORGANIZER_PENDING': '✅'
    };
    const icon = typeIcons[n.type] || '🔔';
    const isUnread = n.isRead === 0;
    const timeStr = formatTime(n.createTime);

    return '<div class="notif-item' + (isUnread ? ' unread' : '') + '" onclick="handleNotificationClick(' + n.id + ', ' + n.isRead + ')">' +
        '<div class="notif-icon">' + icon + '</div>' +
        '<div class="notif-content">' +
            '<div class="notif-title">' + escapeHtml(n.title) + '</div>' +
            '<div class="notif-desc">' + escapeHtml(n.content || '') + '</div>' +
            '<div class="notif-time">' + timeStr + '</div>' +
        '</div>' +
        (isUnread ? '<div class="notif-dot"></div>' : '') +
    '</div>';
}

/**
 * 点击通知项：标记已读
 */
async function handleNotificationClick(id, isRead) {
    if (isRead === 0) {
        try {
            await authFetch('/api/notification/read/' + id, { method: 'PUT' });
            notificationUnreadCount = Math.max(0, notificationUnreadCount - 1);
            updateNotificationBadge();
            await loadNotificationList();
        } catch (e) {}
    }
}

/**
 * 全部标记已读
 */
async function markAllNotificationsRead() {
    try {
        await authFetch('/api/notification/read-all', { method: 'PUT' });
        notificationUnreadCount = 0;
        updateNotificationBadge();
        await loadNotificationList();
    } catch (e) {}
}

/**
 * 格式化时间
 */
function formatTime(timeStr) {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    const now = new Date();
    const diff = now - date;
    if (diff < 60000) return '刚刚';
    if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前';
    if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前';
    if (diff < 604800000) return Math.floor(diff / 86400000) + '天前';
    return date.toLocaleDateString();
}

/**
 * HTML 转义
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 渲染通知铃铛 HTML（插入到页面中）
 * 返回 HTML 字符串
 */
function renderNotificationBell() {
    return '<div class="notification-bell-wrapper" style="position:relative;display:inline-block;">' +
        '<button onclick="toggleNotificationPanel()" title="消息通知" style="background:none;border:none;cursor:pointer;font-size:18px;color:inherit;position:relative;">' +
            '<i class="far fa-bell"></i>' +
            '<span id="notificationBadge" style="display:none;position:absolute;top:-6px;right:-8px;background:#ef4444;color:#fff;font-size:10px;min-width:16px;height:16px;border-radius:8px;align-items:center;justify-content:center;padding:0 4px;font-weight:600;line-height:16px;">0</span>' +
        '</button>' +
        '<div id="notificationPanel" style="display:none;position:absolute;right:0;top:40px;width:360px;max-height:480px;background:#fff;border-radius:12px;box-shadow:0 8px 30px rgba(0,0,0,0.15);z-index:9999;overflow:hidden;">' +
            '<div style="padding:12px 16px;border-bottom:1px solid #f0f0f0;display:flex;justify-content:space-between;align-items:center;">' +
                '<span style="font-weight:600;font-size:15px;color:#1e293b;">消息通知</span>' +
                '<a href="javascript:void(0)" onclick="markAllNotificationsRead()" style="font-size:12px;color:#6366f1;text-decoration:none;">全部已读</a>' +
            '</div>' +
            '<div id="notificationList" style="max-height:400px;overflow-y:auto;"></div>' +
        '</div>' +
    '</div>';
}

// 点击页面其他区域关闭通知面板
document.addEventListener('click', function(e) {
    const wrapper = document.querySelector('.notification-bell-wrapper');
    if (wrapper && !wrapper.contains(e.target) && notificationPanelVisible) {
        notificationPanelVisible = false;
        const panel = document.getElementById('notificationPanel');
        if (panel) panel.style.display = 'none';
    }
});

// 页面加载完成后初始化轮询
document.addEventListener('DOMContentLoaded', function() {
    const userInfo = getUserInfo();
    if (userInfo && userInfo.id) {
        initNotificationPolling();
    }
});
