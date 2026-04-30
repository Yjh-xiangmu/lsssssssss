# 爱心互助社区志愿者管理系统 - 前端开发计划

## 一、后端分析总结

### 1.1 API接口总览（67个接口，18个Controller）

| 模块 | Controller | 接口数 | 基础路径 | 鉴权 |
|------|-----------|--------|---------|------|
| 用户管理 | UserController | 8 | `/api/user` | 4免鉴权+4需JWT |
| 邮箱验证码 | EmailController | 1 | `/api/email` | 免鉴权 |
| 图形验证码 | CaptchaController | 1 | `/api/captcha` | 免鉴权 |
| 数据统计 | StatisticsController | 8 | `/api/admin/statistics` | JWT+管理员 |
| 数据导出 | DataExportController | 4 | `/api/admin/export` | JWT+管理员 |
| 服务证书 | CertificateController | 4 | `/api/certificate` | 1免鉴权+3需JWT |
| 兑换记录 | ExchangeController | 3 | `/api/exchange` | JWT |
| 积分商品 | ProductController | 6 | `/api/product` | 2免鉴权+4需JWT |
| 勋章与成长 | BadgeController | 3 | `/api/badge` | JWT |
| 资讯管理 | ArticleController | 5 | `/api/article` | 2免鉴权+3需JWT |
| 管理员 | AdminController | 7 | `/api/admin` | JWT+管理员 |
| 服务记录 | ServiceRecordController | 5 | `/api/service-record` | JWT |
| 活动类型 | ActivityTypeController | 5 | `/api/activity-type` | JWT |
| 组织者 | OrganizerController | 1 | `/api/organizer` | JWT+组织者/管理员 |
| AI助手 | AiController | 2 | `/api/ai` | JWT |
| 活动管理 | ActivityController | 10 | `/api/activity` | 3免鉴权+7需JWT |
| 消息通知 | NotificationController | 4 | `/api/notification` | JWT |
| 报名与签到 | EnrollmentController | 9 | `/api/enrollment` | JWT |

### 1.2 鉴权机制
- **方式**: JWT Bearer Token，请求头 `Authorization: Bearer <token>`
- **角色**: userType=1(志愿者), userType=2(组织者), userType=3(管理员)
- **权限**: `/api/admin/**` 仅管理员; `/api/organizer/**` 组织者+管理员; 其他已登录用户均可
- **Token有效期**: 24小时
- **登录响应**: `LoginRequestVO` 包含 token + 用户完整信息

### 1.3 统一响应结构
```json
{ "code": 200, "message": "操作成功", "data": {} }
```
分页响应: `Page<T>` 包含 `records`, `total`, `pages`, `current` 等字段

### 1.4 核心业务流程
- **注册**: 支持志愿者/组织者注册，组织者需管理员审核(status=2待审核)
- **登录**: 账号密码登录(需图形验证码) + 邮箱验证码登录(需图形验证码+邮箱验证码)
- **活动流程**: 创建→发布→报名→审核→签到→签退→结算(时长+积分)→生成证书
- **积分兑换**: 浏览商品→兑换(扣积分)→管理员发货
- **成长体系**: 青铜→白银→黄金→铂金→钻石(按时长)，勋章自动颁发

---

## 二、前端项目结构

```
volunteer-frontend/
├── index.html
├── package.json
├── vite.config.js
├── src/
│   ├── main.js
│   ├── App.vue
│   ├── router/
│   │   └── index.js
│   ├── api/
│   │   ├── index.js          # Axios封装
│   │   ├── auth.js           # 登录/注册/验证码
│   │   ├── user.js           # 用户信息/修改密码/头像
│   │   ├── activity.js       # 活动CRUD/列表/详情
│   │   ├── enrollment.js     # 报名/取消/签到/审核
│   │   ├── serviceRecord.js  # 服务记录/补录
│   │   ├── badge.js          # 勋章/成长进度
│   │   ├── certificate.js    # 证书
│   │   ├── notification.js   # 消息通知
│   │   ├── product.js        # 积分商品
│   │   ├── exchange.js       # 兑换记录
│   │   ├── article.js        # 资讯
│   │   ├── admin.js          # 管理员接口
│   │   ├── organizer.js      # 组织者接口
│   │   ├── ai.js             # AI助手
│   │   └── statistics.js     # 数据统计
│   ├── stores/
│   │   └── user.js           # Pinia用户状态管理
│   ├── components/
│   │   ├── AppHeader.vue     # 顶部导航栏
│   │   ├── AppFooter.vue     # 页脚
│   │   ├── Pagination.vue    # 分页组件
│   │   ├── EmptyState.vue    # 空状态
│   │   └── LoadingState.vue  # 加载状态
│   ├── views/
│   │   ├── Login.vue         # 登录页
│   │   ├── Register.vue      # 注册页
│   │   ├── ForgotPassword.vue# 忘记密码
│   │   ├── Home.vue          # 首页(活动列表+资讯)
│   │   ├── ActivityDetail.vue# 活动详情
│   │   ├── MyActivities.vue  # 我的活动(志愿者)
│   │   ├── Profile.vue       # 个人中心
│   │   ├── Badges.vue        # 勋章与成长
│   │   ├── Certificates.vue  # 我的证书
│   │   ├── ServiceRecords.vue# 服务记录
│   │   ├── PointsMall.vue    # 积分商城
│   │   ├── ExchangeRecords.vue# 兑换记录
│   │   ├── Notifications.vue # 消息通知
│   │   ├── AiChat.vue        # AI助手
│   │   ├── ArticleDetail.vue # 资讯详情
│   │   ├── ArticleList.vue   # 资讯列表
│   │   ├── organizer/
│   │   │   ├── Dashboard.vue # 组织者工作台
│   │   │   ├── Activities.vue# 活动管理
│   │   │   ├── ActivityForm.vue# 创建/编辑活动
│   │   │   ├── Enrollments.vue# 报名管理
│   │   │   └── MakeupAudit.vue# 补录审核
│   │   └── admin/
│   │       ├── Dashboard.vue # 管理员仪表盘
│   │       ├── Users.vue     # 用户管理
│   │       ├── Activities.vue# 活动管理
│   │       ├── Products.vue  # 商品管理
│   │       ├── Articles.vue  # 资讯管理
│   │       ├── ActivityTypes.vue# 活动类型管理
│   │       ├── ExchangeOrders.vue# 兑换订单
│   │       └── Statistics.vue# 数据统计
│   └── styles/
│       └── global.css        # 全局样式变量
```

---

## 三、技术选型

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | ^3.4 | 核心框架(Composition API + `<script setup>`) |
| Vue Router 4 | ^4.3 | 路由管理 |
| Pinia | ^2.1 | 状态管理 |
| Axios | ^1.6 | HTTP请求 |
| Element Plus | ^2.6 | UI组件库(按需引入) |
| Vite | ^5.2 | 构建工具 |
| dayjs | ^1.11 | 日期处理 |

---

## 四、路由设计

### 4.1 公开路由(无需登录)
| 路径 | 组件 | 说明 |
|------|------|------|
| `/login` | Login.vue | 登录页 |
| `/register` | Register.vue | 注册页 |
| `/forgot-password` | ForgotPassword.vue | 忘记密码 |
| `/` | Home.vue | 首页(活动列表) |
| `/activity/:id` | ActivityDetail.vue | 活动详情 |
| `/articles` | ArticleList.vue | 资讯列表 |
| `/article/:id` | ArticleDetail.vue | 资讯详情 |
| `/products` | PointsMall.vue | 积分商城(可浏览) |

### 4.2 志愿者路由(需登录,userType=1)
| 路径 | 组件 | 说明 |
|------|------|------|
| `/my-activities` | MyActivities.vue | 我的活动 |
| `/profile` | Profile.vue | 个人中心 |
| `/badges` | Badges.vue | 勋章与成长 |
| `/certificates` | Certificates.vue | 我的证书 |
| `/service-records` | ServiceRecords.vue | 服务记录 |
| `/exchange-records` | ExchangeRecords.vue | 兑换记录 |
| `/notifications` | Notifications.vue | 消息通知 |
| `/ai-chat` | AiChat.vue | AI助手 |

### 4.3 组织者路由(需登录,userType=2)
| 路径 | 组件 | 说明 |
|------|------|------|
| `/organizer/dashboard` | organizer/Dashboard.vue | 工作台 |
| `/organizer/activities` | organizer/Activities.vue | 活动管理 |
| `/organizer/activity/create` | organizer/ActivityForm.vue | 创建活动 |
| `/organizer/activity/edit/:id` | organizer/ActivityForm.vue | 编辑活动 |
| `/organizer/enrollments/:activityId` | organizer/Enrollments.vue | 报名管理 |
| `/organizer/makeup-audit` | organizer/MakeupAudit.vue | 补录审核 |

### 4.4 管理员路由(需登录,userType=3)
| 路径 | 组件 | 说明 |
|------|------|------|
| `/admin/dashboard` | admin/Dashboard.vue | 管理仪表盘 |
| `/admin/users` | admin/Users.vue | 用户管理 |
| `/admin/activities` | admin/Activities.vue | 活动管理 |
| `/admin/products` | admin/Products.vue | 商品管理 |
| `/admin/articles` | admin/Articles.vue | 资讯管理 |
| `/admin/activity-types` | admin/ActivityTypes.vue | 活动类型 |
| `/admin/exchange-orders` | admin/ExchangeOrders.vue | 兑换订单 |
| `/admin/statistics` | admin/Statistics.vue | 数据统计 |

---

## 五、开发任务清单

### 阶段一：项目基础搭建
1. 创建 `package.json` - 项目依赖配置
2. 创建 `vite.config.js` - Vite配置(代理、别名)
3. 创建 `index.html` - 入口HTML
4. 创建 `src/main.js` - Vue应用初始化(Element Plus按需引入、Pinia、Router)
5. 创建 `src/styles/global.css` - 全局样式变量(蓝白主色调)
6. 创建 `src/api/index.js` - Axios封装(baseURL、Token拦截器、错误处理)
7. 创建 `src/stores/user.js` - Pinia用户状态管理
8. 创建 `src/router/index.js` - 路由配置+全局守卫

### 阶段二：API模块封装
9. 创建 `src/api/auth.js` - 登录/注册/验证码/忘记密码
10. 创建 `src/api/user.js` - 用户信息/修改密码/头像
11. 创建 `src/api/activity.js` - 活动相关
12. 创建 `src/api/enrollment.js` - 报名/签到相关
13. 创建 `src/api/serviceRecord.js` - 服务记录
14. 创建 `src/api/badge.js` - 勋章/成长
15. 创建 `src/api/certificate.js` - 证书
16. 创建 `src/api/notification.js` - 消息通知
17. 创建 `src/api/product.js` - 积分商品
18. 创建 `src/api/exchange.js` - 兑换记录
19. 创建 `src/api/article.js` - 资讯
20. 创建 `src/api/admin.js` - 管理员接口
21. 创建 `src/api/organizer.js` - 组织者接口
22. 创建 `src/api/ai.js` - AI助手
23. 创建 `src/api/statistics.js` - 数据统计

### 阶段三：通用组件
24. 创建 `src/components/AppHeader.vue` - 顶部导航(角色菜单、未读消息数、用户信息)
25. 创建 `src/components/AppFooter.vue` - 页脚
26. 创建 `src/components/Pagination.vue` - 分页组件
27. 创建 `src/components/EmptyState.vue` - 空状态
28. 创建 `src/components/LoadingState.vue` - 加载状态

### 阶段四：根组件与公开页面
29. 创建 `src/App.vue` - 根组件(导航+路由视图+页脚)
30. 创建 `src/views/Login.vue` - 登录页(账号登录+邮箱登录+图形验证码)
31. 创建 `src/views/Register.vue` - 注册页(含头像上传)
32. 创建 `src/views/ForgotPassword.vue` - 忘记密码页
33. 创建 `src/views/Home.vue` - 首页(活动列表+搜索筛选+资讯推荐)
34. 创建 `src/views/ActivityDetail.vue` - 活动详情(报名/取消/状态展示)
35. 创建 `src/views/ArticleList.vue` - 资讯列表
36. 创建 `src/views/ArticleDetail.vue` - 资讯详情

### 阶段五：志愿者页面
37. 创建 `src/views/MyActivities.vue` - 我的活动(报名状态筛选)
38. 创建 `src/views/Profile.vue` - 个人中心(信息修改/密码修改/头像上传)
39. 创建 `src/views/Badges.vue` - 勋章与成长(勋章墙+等级进度)
40. 创建 `src/views/Certificates.vue` - 我的证书(列表+下载)
41. 创建 `src/views/ServiceRecords.vue` - 服务记录(含补录申请)
42. 创建 `src/views/ExchangeRecords.vue` - 兑换记录
43. 创建 `src/views/Notifications.vue` - 消息通知(未读/已读/全部已读)
44. 创建 `src/views/AiChat.vue` - AI助手(对话+年度报告)
45. 创建 `src/views/PointsMall.vue` - 积分商城(商品列表+兑换)

### 阶段六：组织者页面
46. 创建 `src/views/organizer/Dashboard.vue` - 工作台(待审核数/今日活动)
47. 创建 `src/views/organizer/Activities.vue` - 活动管理(列表+发布/取消)
48. 创建 `src/views/organizer/ActivityForm.vue` - 创建/编辑活动
49. 创建 `src/views/organizer/Enrollments.vue` - 报名管理(审核/签到/签退/结算)
50. 创建 `src/views/organizer/MakeupAudit.vue` - 补录审核

### 阶段七：管理员页面
51. 创建 `src/views/admin/Dashboard.vue` - 管理仪表盘(全局统计)
52. 创建 `src/views/admin/Users.vue` - 用户管理(CRUD+封禁/审核)
53. 创建 `src/views/admin/Activities.vue` - 活动管理
54. 创建 `src/views/admin/Products.vue` - 商品管理(CRUD)
55. 创建 `src/views/admin/Articles.vue` - 资讯管理(CRUD)
56. 创建 `src/views/admin/ActivityTypes.vue` - 活动类型管理
57. 创建 `src/views/admin/ExchangeOrders.vue` - 兑换订单(发货)
58. 创建 `src/views/admin/Statistics.vue` - 数据统计(图表展示)

---

## 六、设计规范

### 6.1 配色方案
- **主色**: `#409EFF` (Element Plus默认蓝，低饱和度)
- **背景**: `#F5F7FA` (浅灰白)
- **卡片**: `#FFFFFF`
- **文字主色**: `#303133`
- **文字次色**: `#909399`
- **成功**: `#67C23A`
- **警告**: `#E6A23C`
- **危险**: `#F56C6C`
- **信息**: `#909399`

### 6.2 状态映射
- 活动状态: 0=草稿, 1=招募中, 2=进行中, 3=已结束, 4=已取消
- 审核状态: 0=待审核, 1=通过, 2=拒绝
- 用户状态: 0=禁用, 1=正常, 2=待审核
- 兑换状态: 0=待发货, 1=已发货

### 6.3 关键约束
- 所有界面文案、提示、占位符、错误信息使用**中文**
- 前端代码注释使用**英文**
- 关键逻辑(路由守卫、API封装、权限判断)添加清晰注释
- 表单提交按钮异步请求期间禁用，防止重复提交
- 每个页面处理 Loading/Success/Error/Empty 四种状态
- 以桌面端体验为主，移动端基本可访问
