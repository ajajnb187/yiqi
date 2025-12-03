# AI智能体功能 - 部署指南

## 🎯 功能权限划分

### 👥 普通用户功能（用户端）
**页面路径：** `/ai-assistant`  
**组件文件：** `src/views/AIAssistant.vue`

**功能列表：**
1. ✅ **智能对话** - 咨询设备、预约、使用等问题
2. ✅ **设备推荐** - 根据需求智能推荐合适设备
3. ✅ **预约检测** - 检查时间冲突，推荐可用时段

**后端接口：**
- `POST /api/ai/agent/chat` - 通用对话
- `POST /api/ai/agent/recommend-equipment` - 设备推荐
- `POST /api/ai/agent/check-conflict` - 冲突检测
- `POST /api/ai/agent/qa` - 智能问答

### 👨‍💼 管理员功能（后台管理）
**页面路径：** `/admin/ai-analysis`  
**组件文件：** `src/views/Admin/AIAnalysis.vue`  
**权限要求：** 需要管理员登录

**功能列表：**
1. ✅ **平台概览** - 整体运营数据统计
2. ✅ **设备分析** - 设备使用率、状态分布
3. ✅ **预约分析** - 预约趋势、完成率分析
4. ✅ **用户分析** - 用户活跃度、行为分析
5. ✅ **快速设备分析** - 指定设备ID的详细分析
6. ✅ **快速用户分析** - 指定用户ID的行为分析

**后端接口：**
- `GET /api/ai/agent/analysis-report?type=xxx` - 生成分析报告
- `GET /api/ai/agent/analyze-equipment/{id}` - 设备分析
- `GET /api/ai/agent/analyze-user/{id}` - 用户分析

## 📁 项目文件结构

```
后端 (yiqi-springboot):
src/main/java/org/example/yiqispringboot/
├── ai/
│   ├── config/
│   │   └── AIConfig.java                      # AI配置
│   ├── controller/
│   │   └── AIAgentController.java             # REST API（用户+管理员）
│   ├── service/
│   │   └── AIAgentService.java                # 业务逻辑
│   └── tools/
│       ├── EquipmentQueryTools.java           # 设备查询（用户）
│       ├── ReservationTools.java              # 预约管理（用户）
│       └── DatabaseQueryTools.java            # 数据统计（管理员）

前端 (yiqi-qian):
src/
├── api/
│   └── ai.js                                  # AI API封装
├── views/
│   ├── AIAssistant.vue                        # 用户端AI助手
│   └── Admin/
│       └── AIAnalysis.vue                     # 管理员AI分析
└── router/
    └── index.js                               # 路由配置
```

## 🚀 部署步骤

### 1. 后端部署

#### 步骤1：配置API Key
```bash
# 方式1：环境变量（推荐）
# Windows
setx DASHSCOPE_API_KEY "sk-xxxxxxxxxxxxx"

# Linux/Mac
export DASHSCOPE_API_KEY="sk-xxxxxxxxxxxxx"

# 方式2：修改 application.yml
spring:
  ai:
    dashscope:
      api-key: sk-xxxxxxxxxxxxx
```

#### 步骤2：启动后端服务
```bash
cd d:\桌面\wzxy-yiqi\yiqi-springboot
mvn clean package
mvn spring-boot:run
```

#### 步骤3：验证服务
```bash
curl http://localhost:8080/api/ai/agent/health
# 预期返回：{"code":200,"message":"success","data":{"status":"UP",...}}
```

### 2. 前端部署

#### 步骤1：安装依赖
```bash
cd d:\桌面\wzxy-yiqi\yiqi-qian
npm install
```

#### 步骤2：启动开发服务器
```bash
npm run dev
```

#### 步骤3：访问页面
- 用户端：http://localhost:5173/ai-assistant
- 管理员端：http://localhost:5173/admin/ai-analysis

### 3. 生产环境部署

#### 前端构建
```bash
npm run build
# 构建产物在 dist/ 目录
```

#### 后端打包
```bash
mvn clean package -DskipTests
# JAR文件在 target/ 目录
```

#### 运行JAR
```bash
java -jar target/yiqi-springboot-0.0.1-SNAPSHOT.jar \
  --spring.ai.dashscope.api-key=sk-xxxxxxxxxxxxx
```

## 🔐 权限控制说明

### 用户端功能
- 无需登录即可访问AI助手基础功能
- 建议：可以添加登录验证，限制使用频率

### 管理员端功能
- **必须**使用管理员账号登录
- 路由已配置 `requireAuth` 和 `requireAdmin` 检查
- 位于后台管理系统 `/admin` 路径下

## 📊 功能使用场景

### 用户端场景
```
场景1：新用户查找设备
用户 → 智能对话："我需要做DNA测序，有什么设备？"
AI → 搜索设备 → 推荐合适设备

场景2：预约前检查
用户 → 预约检测：输入设备ID和时间
AI → 检查冲突 → 推荐可用时段

场景3：设备需求匹配
用户 → 设备推荐：描述详细需求
AI → 智能分析 → 推荐最佳设备
```

### 管理员场景
```
场景1：运营分析
管理员 → 生成平台概览报告
AI → 统计数据 → 生成分析报告

场景2：设备优化
管理员 → 设备分析
AI → 分析使用率 → 给出优化建议

场景3：用户行为分析
管理员 → 用户活跃度分析
AI → 分析预约习惯 → 提供运营建议
```

## 🎨 界面截图位置说明

### 用户端（导航栏）
建议在导航栏添加 AI助手 入口：
```vue
<!-- 在主导航栏中 -->
<el-menu-item index="/ai-assistant">
  <el-icon><Robot /></el-icon>
  <span>AI助手</span>
</el-menu-item>
```

### 管理员端（后台侧边栏）
已在管理员路由中配置，需在后台侧边栏添加菜单：
```vue
<!-- 在 Admin/Layout.vue 的侧边栏中 -->
<el-menu-item index="/admin/ai-analysis">
  <el-icon><DataAnalysis /></el-icon>
  <span>AI数据分析</span>
</el-menu-item>
```

## ⚠️ 注意事项

### API Key 安全
1. ❌ 不要将API Key提交到代码仓库
2. ✅ 使用环境变量管理
3. ✅ 生产环境使用密钥管理服务

### 功能隔离
1. ✅ 用户端只能访问用户功能
2. ✅ 管理员端需要权限验证
3. ✅ 敏感数据（统计信息）仅管理员可见

### 性能优化
1. 建议对AI调用添加频率限制
2. 缓存常见问题的答案
3. 对大量数据查询添加分页

### 错误处理
1. API调用失败有友好提示
2. 网络超时自动重试
3. 日志记录便于排查问题

## 📝 测试清单

### 用户端测试
- [ ] 智能对话功能正常
- [ ] 设备推荐返回结果
- [ ] 预约冲突检测准确
- [ ] 页面样式显示正确
- [ ] 移动端适配正常

### 管理员端测试
- [ ] 权限验证生效（非管理员无法访问）
- [ ] 四种报告类型都能生成
- [ ] 设备分析功能正常
- [ ] 用户分析功能正常
- [ ] 报告可以复制

### API测试
- [ ] 所有接口返回正确
- [ ] 错误处理正常
- [ ] 响应时间合理（< 10s）
- [ ] 并发请求处理正常

## 🔧 故障排查

### 问题1：AI不响应
**检查：**
- API Key是否正确配置
- 后端服务是否启动
- 网络连接是否正常
- 查看后端日志：`AI Tool Called:` 日志

### 问题2：管理员无法访问
**检查：**
- 是否使用管理员账号登录
- 路由权限配置是否正确
- 用户角色字段是否为 `admin`

### 问题3：前端请求失败
**检查：**
- 后端地址配置（默认 http://localhost:8080/api）
- CORS跨域配置
- Token是否过期

## 📚 相关文档

- `AI_AGENT_README.md` - 后端完整技术文档
- `AI_FRONTEND_GUIDE.md` - 前端使用指南
- `QUICK_START.md` - 快速启动指南

---

**版本：** 1.0.0  
**最后更新：** 2024-12-01  
**维护者：** AI Team
