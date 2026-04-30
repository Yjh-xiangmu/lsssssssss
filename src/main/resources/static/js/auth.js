/**
 * 认证与请求工具模块
 * 统一封装 fetch 请求，自动携带 JWT Token，自动处理 401 未授权响应
 */

const API_BASE = 'http://localhost:8080';

/**
 * 获取存储的 Token
 */
function getToken() {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    return userInfo.token || '';
}

/**
 * 获取存储的用户信息
 */
function getUserInfo() {
    return JSON.parse(localStorage.getItem('userInfo') || '{}');
}

/**
 * 带认证的 fetch 请求封装
 * 自动在请求头中添加 Authorization: Bearer <token>
 * 遇到 401 响应自动跳转登录页
 *
 * @param {string} url - 请求路径（相对路径，如 /api/user/1）
 * @param {object} options - fetch 选项
 * @returns {Promise<Response>}
 */
async function authFetch(url, options = {}) {
    const token = getToken();

    // 合并请求头，自动添加 Authorization
    const headers = {
        ...(options.headers || {})
    };

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    // 如果有 body 且不是 FormData，自动设置 Content-Type
    if (options.body && !(options.body instanceof FormData)) {
        if (!headers['Content-Type']) {
            headers['Content-Type'] = 'application/json';
        }
    }

    const fullUrl = url.startsWith('http') ? url : API_BASE + url;

    const response = await fetch(fullUrl, {
        ...options,
        headers
    });

    // 处理 401 未授权响应：跳转到登录页
    if (response.status === 401) {
        localStorage.removeItem('userInfo');
        alert('登录已过期，请重新登录');
        window.location.href = 'login.html';
        throw new Error('未授权');
    }

    // 处理 403 权限不足
    if (response.status === 403) {
        const result = await response.json();
        alert(result.message || '权限不足');
        throw new Error('权限不足');
    }

    return response;
}

/**
 * 带认证的 GET 请求
 */
async function authGet(url) {
    return authFetch(url, { method: 'GET' });
}

/**
 * 带认证的 POST 请求（JSON body）
 */
async function authPost(url, data) {
    return authFetch(url, {
        method: 'POST',
        body: JSON.stringify(data)
    });
}

/**
 * 带认证的 PUT 请求（JSON body）
 */
async function authPut(url, data) {
    return authFetch(url, {
        method: 'PUT',
        body: data ? JSON.stringify(data) : undefined
    });
}

/**
 * 带认证的 DELETE 请求
 */
async function authDelete(url) {
    return authFetch(url, { method: 'DELETE' });
}
