# AI智能体功能使用文档

## 📋 概述

本项目集成了 **Spring AI Alibaba** 和 **Langchain4j**，实现了基于阿里云百炼大模型（Qwen-Max）的智能体系统，为仪器设备管理平台提供智能化功能。

## 🎯 核心技术

- **Spring AI 1.0.0** - Spring生态的AI应用框架
- **Spring AI Alibaba 1.0.0.2** - 阿里云百炼集成
- **Langchain4j 0.36.2** - Java版本的LangChain框架
- **阿里云百炼 DashScope** - 大语言模型服务
- **Tool Calling** - 函数调用机制，让AI自动调用Java方法

## 🚀 功能列表

### 1. 设备智能查询与推荐 (EquipmentQueryTools)
- ✅ **关键词搜索** - 根据设备名称、型号、厂家等关键词智能搜索设备
- ✅ **详细信息查询** - 获取设备的完整规格参数和使用统计
- ✅ **智能推荐** - 根据用户需求自动匹配和推荐最合适的设备
- ✅ **状态筛选** - 按设备状态（可用、使用中、维护中等）筛选
- ✅ **可用设备列表** - 快速获取所有可用设备

**工具方法：**
```java
@Tool searchEquipment(String keyword)              // 搜索设备
@Tool getEquipmentDetail(Long equipmentId)         // 获取详情
@Tool listEquipmentByStatus(String status)         // 按状态筛选
@Tool listAvailableEquipment()                     // 可用设备
@Tool recommendEquipment(String requirements)      // 智能推荐
```

### 2. 预约管理与智能排期 (ReservationTools)
- ✅ **冲突检测** - 检查指定时间段是否有预约冲突
- ✅ **智能排期** - 自动推荐可用的预约时间段
- ✅ **预约记录查询** - 查看设备的历史和当前预约
- ✅ **用户统计** - 分析用户的预约习惯和完成率

**工具方法：**
```java
@Tool checkReservationConflict(Long equipmentId, String startTime, String endTime)
@Tool recommendAvailableTimeSlots(Long equipmentId, int durationHours)
@Tool getEquipmentReservations(Long equipmentId, String scope)
@Tool getUserReservationStats(Long userId)
```

### 3. 数据分析与统计 (DatabaseQueryTools)
- ✅ **设备状态分布** - 统计各状态设备数量
- ✅ **预约状态分布** - 统计预约状态分布
- ✅ **预约趋势分析** - 查看预约数量变化趋势
- ✅ **使用率排行** - 最受欢迎的设备排行榜
- ✅ **学院分布** - 各学院设备分布统计
- ✅ **用户活跃度** - 用户预约次数排行
- ✅ **平台概览** - 整体运营数据概览

**工具方法：**
```java
@Tool getEquipmentStatusDistribution()
@Tool getReservationStatusDistribution()
@Tool getReservationTrend(int days)
@Tool getTopUsedEquipment(int limit)
@Tool getEquipmentDistributionByCollege()
@Tool getTopActiveUsers(int limit)
@Tool getPlatformOverview()
```

## 🔧 AI工具调用机制详解

### Tool Calling原理

Spring AI的Tool Calling机制允许AI模型自动调用Java方法来获取数据或执行操作：

```
用户问题 → AI分析 → 判断需要哪些工具 → 自动调用工具 → 获取结果 → 生成回答
```

### 实现步骤

#### 1. 定义工具类
使用 `@Tool` 注解标记方法，使用 `@ToolParam` 描述参数：

```java
@Component
public class EquipmentQueryTools {
    
    @Tool(description = "根据设备名称或关键词搜索设备")
    public String searchEquipment(
            @ToolParam(description = "搜索关键词") String keyword) {
        // 实现搜索逻辑
        return "设备列表结果...";
    }
}
```

**关键点：**
- `@Tool` 的 `description` 非常重要，AI会根据描述判断何时调用
- `@ToolParam` 帮助AI理解参数的含义和用途
- 返回值类型必须是可序列化的（通常用String）

#### 2. 注册工具到ChatClient
在ChatClient调用时注册工具：

```java
String response = chatClient.prompt()
    .user(userMessage)
    .tools(equipmentQueryTools, reservationTools, databaseQueryTools)
    .call()
    .content();
```

#### 3. AI自动调用流程

```
示例：用户问"有哪些显微镜设备？"

1. AI收到问题，分析需要查询设备信息
2. AI发现有 searchEquipment 工具可用
3. AI构造工具调用：searchEquipment("显微镜")
4. Spring AI执行Java方法，获取结果
5. AI整理结果，生成友好的回答
```

**实际调用日志：**
```
AI Tool Called: searchEquipment with keyword=显微镜
找到以下设备：
【设备ID：1】
设备名称：扫描电子显微镜
设备型号：JSM-7800F
...
```

### 工具调用的自动化

用户**不需要**显式说"调用某个工具"，AI会自动判断：

```
❌ 错误：用户: "调用searchEquipment工具查询显微镜"
✅ 正确：用户: "有哪些显微镜？"
✅ 正确：用户: "我想找显微镜设备"
✅ 正确：用户: "推荐一个适合做材料分析的设备"
```

## 📝 配置说明

### 1. 获取API Key

访问 [阿里云百炼控制台](https://bailian.console.aliyun.com/?apiKey=1&tab=api#/api) 获取 API Key

### 2. 配置 application.yml

```yaml
spring:
  ai:
    dashscope:
      api-key: ${DASHSCOPE_API_KEY:your-api-key-here}  # 设置环境变量或直接填写
      chat:
        options:
          model: qwen-max          # 使用qwen-max模型
          temperature: 0.7         # 创造性参数 0-1
          max-tokens: 2000         # 最大token数
```

### 3. 设置环境变量（推荐）

**Windows:**
```cmd
setx DASHSCOPE_API_KEY "your-actual-api-key"
```

**Linux/Mac:**
```bash
export DASHSCOPE_API_KEY="your-actual-api-key"
```

## 🌐 API接口文档

### 基础路径
```
http://localhost:8080/api/ai/agent
```

### 1. 通用对话接口

**POST** `/chat`

```json
// 请求
{
  "message": "有哪些可用的显微镜设备？"
}

// 响应
{
  "code": 200,
  "message": "success",
  "data": "当前有以下可用的显微镜设备：\n1. 扫描电子显微镜 (位置：实验楼A301)..."
}
```

### 2. 流式对话接口（SSE）

**GET** `/chat/stream?message=xxx`

返回 Server-Sent Events 流式响应，实时获取AI生成内容。

### 3. 设备智能推荐

**POST** `/recommend-equipment`

```json
{
  "requirements": "我需要做材料表面分析，需要高分辨率"
}
```

### 4. 预约冲突检测

**POST** `/check-conflict`

```json
{
  "equipmentId": 1,
  "startTime": "2024-12-01 09:00",
  "endTime": "2024-12-01 11:00"
}
```

### 5. 数据分析报告

**GET** `/analysis-report?type=overview`

类型选项：
- `overview` - 平台整体概览
- `equipment` - 设备分析
- `reservation` - 预约分析
- `user` - 用户分析

### 6. 设备状态分析

**GET** `/analyze-equipment/{equipmentId}`

### 7. 用户行为分析

**GET** `/analyze-user/{userId}`

### 8. 智能问答

**POST** `/qa`

```json
{
  "question": "如何预约设备？"
}
```

### 9. 健康检查

**GET** `/health`

## 💡 使用示例

### 示例1：智能设备搜索
```
用户：有哪些光谱仪？
AI：找到以下设备：
【设备ID：5】
设备名称：红外光谱仪
设备型号：FTIR-8400S
位置：化学楼203
状态：可用
预约次数：45次
```

### 示例2：预约时间推荐
```
用户：我想预约ID为3的设备，需要3小时，什么时候有空？
AI：设备'透射电子显微镜'未来7天的可用时段推荐（需要3小时）：
✓ 2024-12-02 09:00 - 12:00 (上午)
✓ 2024-12-02 14:00 - 17:00 (下午)
✓ 2024-12-03 09:00 - 12:00 (上午)
```

### 示例3：数据分析
```
用户：分析一下最近的设备使用情况
AI：[自动调用多个统计工具]
平台运营数据概览：
【设备统计】
  总设备数：50 台
  可用设备：42 台
  可用率：84.0%
  
【预约统计】
  总预约数：1250 个
  已完成：980 个
  完成率：78.4%
  今日新增：15 个
```

### 示例4：智能推荐
```
用户：推荐一个适合做蛋白质分析的设备
AI：[分析设备特性和用户需求]
根据您的需求，推荐以下设备：

【液相色谱质谱联用仪】(ID:8)
  型号：LCMS-8060
  位置：生物楼401
  预约次数：68次
  评分：4.8

推荐理由：该设备特别适合蛋白质分析，具有高灵敏度和高分辨率...
```

## 🛠️ 开发指南

### 添加新的工具

1. 在对应的Tools类中添加方法：

```java
@Tool(description = "清晰描述工具的功能和使用场景")
public String yourToolMethod(
        @ToolParam(description = "参数说明") String param) {
    // 实现逻辑
    return "返回结果";
}
```

2. AI会自动发现新工具，无需额外配置

### 调试技巧

1. 查看日志输出：
```
AI Tool Called: searchEquipment with keyword=显微镜
```

2. 使用健康检查接口测试：
```bash
curl http://localhost:8080/api/ai/agent/health
```

3. 先测试单个工具是否正常工作

## ⚠️ 注意事项

1. **API Key安全**
   - 不要将API Key提交到代码仓库
   - 使用环境变量或配置中心管理

2. **Token限制**
   - qwen-max默认限制2000 tokens
   - 长对话可能被截断

3. **工具描述**
   - description必须准确清晰
   - AI根据描述判断是否调用工具

4. **错误处理**
   - 工具方法应捕获异常并返回友好错误信息
   - 避免返回null

5. **性能优化**
   - 工具方法应快速响应
   - 避免耗时操作
   - 考虑使用缓存

## 🔍 常见问题

**Q: AI没有调用我的工具？**
A: 检查@Tool的description是否清晰，AI可能不理解何时应该调用

**Q: 工具调用失败？**
A: 查看日志中的错误信息，检查方法实现是否正确

**Q: 如何让AI调用多个工具？**
A: AI会自动判断，可以在问题中包含多个需求

**Q: 可以禁用某些工具吗？**
A: 在chatClient.tools()中只注册需要的工具即可

## 📚 参考资源

- [Spring AI官方文档](https://docs.spring.io/spring-ai/reference/)
- [Spring AI Alibaba文档](https://java2ai.com)
- [阿里云百炼平台](https://bailian.console.aliyun.com/)
- [Langchain4j文档](https://docs.langchain4j.dev/)

## 🎉 快速开始

1. 配置API Key
2. 启动应用：`mvn spring-boot:run`
3. 访问健康检查：`http://localhost:8080/api/ai/agent/health`
4. 发送第一个问题：
```bash
curl -X POST http://localhost:8080/api/ai/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "有哪些可用的设备？"}'
```

## 📊 架构图

```
┌─────────────┐
│   用户请求   │
└──────┬──────┘
       │
       ▼
┌─────────────────────┐
│  AIAgentController  │  ← REST API接口
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│  AIAgentService     │  ← 业务逻辑层
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│   ChatClient        │  ← Spring AI核心
│  (DashScope Model)  │
└──────┬──────────────┘
       │
       ├─────────────────────┐
       │                     │
       ▼                     ▼
┌──────────────┐    ┌──────────────┐
│EquipmentQuery│    │ Reservation  │  ← Tool工具类
│    Tools     │    │    Tools     │     (自动调用)
└──────────────┘    └──────────────┘
       │                     │
       ▼                     ▼
┌─────────────────────────────────┐
│     业务Service和数据库访问       │
└─────────────────────────────────┘
```

---

**版本:** 1.0.0  
**最后更新:** 2024-12-01  
**维护者:** AI Team
