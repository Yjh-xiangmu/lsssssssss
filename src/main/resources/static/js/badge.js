/**
 * 勋章与成长体系展示组件
 * 依赖 auth.js
 */

/**
 * 加载并渲染勋章墙（所有勋章，已获得亮色+未获得灰色）
 */
async function renderBadgeWall(containerId) {
    const container = document.getElementById(containerId);
    if (!container) return;

    try {
        const res = await authFetch('/api/badge/all');
        const r = await res.json();
        if (r.code === 200 && r.data.length > 0) {
            container.innerHTML = r.data.map(b => {
                const levelColors = { 1: '#60a5fa', 2: '#a78bfa', 3: '#fbbf24' };
                const borderColor = b.earned ? (levelColors[b.level] || '#60a5fa') : '#334155';
                const opacity = b.earned ? '1' : '0.35';
                const label = b.earned ? b.name : '???';
                const earnTime = b.earnTime ? '<div style="font-size:10px;color:#94a3b8;margin-top:2px;">' + formatTime(b.earnTime) + '</div>' : '';
                return '<div class="badge-item" title="' + escapeHtml(b.description) + '" style="' +
                    'display:inline-flex;flex-direction:column;align-items:center;justify-content:center;' +
                    'width:80px;height:90px;margin:6px;border-radius:12px;' +
                    'border:2px solid ' + borderColor + ';' +
                    'opacity:' + opacity + ';cursor:pointer;transition:all 0.3s;' +
                    'background:rgba(30,41,59,0.6);">' +
                    '<span style="font-size:28px;">' + b.icon + '</span>' +
                    '<span style="font-size:11px;color:#e2e8f0;margin-top:4px;font-weight:600;">' + label + '</span>' +
                    earnTime +
                '</div>';
            }).join('');
        } else {
            container.innerHTML = '<div style="text-align:center;padding:20px;color:#94a3b8;">暂无勋章</div>';
        }
    } catch(e) {
        container.innerHTML = '<div style="text-align:center;padding:20px;color:#f87171;">加载失败</div>';
    }
}

/**
 * 加载并渲染我的勋章（仅已获得的，横向滚动）
 */
async function renderMyBadgesScroll(containerId) {
    const container = document.getElementById(containerId);
    if (!container) return;

    try {
        const res = await authFetch('/api/badge/my');
        const r = await res.json();
        if (r.code === 200 && r.data.length > 0) {
            container.innerHTML = r.data.map(b => {
                return '<div class="badge-scroll-item" title="' + escapeHtml(b.description) + '" style="' +
                    'display:inline-flex;flex-direction:column;align-items:center;justify-content:center;' +
                    'min-width:64px;height:72px;margin:0 8px;border-radius:10px;' +
                    'background:linear-gradient(135deg,rgba(99,102,241,0.15),rgba(59,130,246,0.1));' +
                    'border:1px solid rgba(99,102,241,0.3);cursor:pointer;">' +
                    '<span style="font-size:24px;">' + b.icon + '</span>' +
                    '<span style="font-size:10px;color:#a5b4fc;margin-top:2px;">' + b.name + '</span>' +
                '</div>';
            }).join('');
        } else {
            container.innerHTML = '<div style="text-align:center;padding:10px;color:#94a3b8;font-size:13px;">暂无勋章，参与志愿服务即可获得</div>';
        }
    } catch(e) {
        container.innerHTML = '';
    }
}

/**
 * 加载并渲染成长进度条
 */
async function renderLevelProgress(containerId) {
    const container = document.getElementById(containerId);
    if (!container) return;

    try {
        const res = await authFetch('/api/badge/my-progress');
        const r = await res.json();
        if (r.code === 200) {
            const d = r.data;
            const levelIcons = ['🥉', '🥈', '🥇', '💎', '👑'];
            const levelColors = ['#cd7f32', '#c0c0c0', '#ffd700', '#b9f2ff', '#ff6b6b'];
            const icon = levelIcons[d.currentLevel - 1] || '🥉';
            const color = levelColors[d.currentLevel - 1] || '#cd7f32';
            const progress = Math.round(d.progress || 0);

            container.innerHTML =
                '<div style="display:flex;align-items:center;gap:16px;margin-bottom:12px;">' +
                    '<span style="font-size:36px;">' + icon + '</span>' +
                    '<div style="flex:1;">' +
                        '<div style="display:flex;justify-content:space-between;align-items:baseline;margin-bottom:6px;">' +
                            '<span style="font-size:16px;font-weight:700;color:' + color + ';">' + d.currentLevelName + '志愿者</span>' +
                            '<span style="font-size:12px;color:#94a3b8;">' + d.totalHours + 'h / ' + d.nextLevelHours + 'h</span>' +
                        '</div>' +
                        '<div style="width:100%;height:8px;background:#1e293b;border-radius:4px;overflow:hidden;">' +
                            '<div style="width:' + progress + '%;height:100%;background:linear-gradient(90deg,' + color + ',' + color + 'aa);border-radius:4px;transition:width 0.5s;"></div>' +
                        '</div>' +
                        '<div style="display:flex;justify-content:space-between;margin-top:4px;">' +
                            '<span style="font-size:11px;color:#64748b;">' + progress + '%</span>' +
                            '<span style="font-size:11px;color:#64748b;">下一等级：' + d.nextLevelName + '</span>' +
                        '</div>' +
                    '</div>' +
                '</div>' +
                '<div style="text-align:center;font-size:12px;color:#94a3b8;">已获得 ' + d.earnedBadgeCount + ' / ' + d.totalBadgeCount + ' 枚勋章</div>';
        }
    } catch(e) {
        container.innerHTML = '';
    }
}
