package org.example.yiqispringboot.ai.controller;

import java.util.Map;

import org.example.yiqispringboot.ai.service.AIAgentService;
import org.example.yiqispringboot.common.Result;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * AI智能体控制器
 * 提供AI相关的REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/ai/agent")
@RequiredArgsConstructor
public class AIAgentController {

    private final AIAgentService aiAgentService;

    /**
     * 通用AI对话接口
     * POST /api/ai/agent/chat
     * 
     * @param request 包含message字段的请求体
     * @return AI回复
     */
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        
        if (message == null || message.trim().isEmpty()) {
            return Result.error("消息内容不能为空");
        }
        
        log.info("Received chat request: {}", message);
        
        try {
            String response = aiAgentService.chat(message);
            return Result.success(response);
        } catch (Exception e) {
            log.error("Chat request failed", e);
            return Result.error("处理失败：" + e.getMessage());
        }
    }

    /**
     * 流式对话接口（SSE）
     * GET /api/ai/agent/chat/stream?message=xxx
     * 
     * @param message 用户消息
     * @return 流式响应
     */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String message) {
        log.info("Received stream chat request: {}", message);
        
        if (message == null || message.trim().isEmpty()) {
            return Flux.just("data: 消息内容不能为空\n\n");
        }
        
        return aiAgentService.chatStream(message)
            .map(chunk -> "data: " + chunk + "\n\n")
            .onErrorResume(e -> {
                log.error("Stream chat failed", e);
                return Flux.just("data: [ERROR] " + e.getMessage() + "\n\n");
            });
    }

    /**
     * 设备智能推荐
     * POST /api/ai/agent/recommend-equipment
     * 
     * @param request 包含requirements字段的请求体
     * @return 推荐结果
     */
    @PostMapping("/recommend-equipment")
    public Result<String> recommendEquipment(@RequestBody Map<String, String> request) {
        String requirements = request.get("requirements");
        
        if (requirements == null || requirements.trim().isEmpty()) {
            return Result.error("需求描述不能为空");
        }
        
        log.info("Received equipment recommendation request: {}", requirements);
        
        try {
            String response = aiAgentService.recommendEquipment(requirements);
            return Result.success(response);
        } catch (Exception e) {
            log.error("Equipment recommendation failed", e);
            return Result.error("推荐失败：" + e.getMessage());
        }
    }

    /**
     * 预约冲突检测
     * POST /api/ai/agent/check-conflict
     * 
     * @param request 包含equipmentId, startTime, endTime的请求体
     * @return 检测结果
     */
    @PostMapping("/check-conflict")
    public Result<String> checkConflict(@RequestBody Map<String, Object> request) {
        try {
            Long equipmentId = Long.parseLong(request.get("equipmentId").toString());
            String startTime = request.get("startTime").toString();
            String endTime = request.get("endTime").toString();
            
            log.info("Checking conflict for equipment {}: {} - {}", equipmentId, startTime, endTime);
            
            String response = aiAgentService.checkReservationConflict(equipmentId, startTime, endTime);
            return Result.success(response);
            
        } catch (Exception e) {
            log.error("Check conflict failed", e);
            return Result.error("检测失败：" + e.getMessage());
        }
    }

    /**
     * 生成数据分析报告
     * GET /api/ai/agent/analysis-report?type=overview
     * 
     * @param type 分析类型：overview, equipment, reservation, user
     * @return 分析报告
     */
    @GetMapping("/analysis-report")
    public Result<String> generateReport(@RequestParam(defaultValue = "overview") String type) {
        log.info("Generating analysis report: {}", type);
        
        try {
            String response = aiAgentService.generateAnalysisReport(type);
            return Result.success(response);
        } catch (Exception e) {
            log.error("Generate report failed", e);
            return Result.error("生成报告失败：" + e.getMessage());
        }
    }

    /**
     * 设备状态分析
     * GET /api/ai/agent/analyze-equipment/{equipmentId}
     * 
     * @param equipmentId 设备ID
     * @return 分析结果
     */
    @GetMapping("/analyze-equipment/{equipmentId}")
    public Result<String> analyzeEquipment(@PathVariable Long equipmentId) {
        log.info("Analyzing equipment: {}", equipmentId);
        
        try {
            String response = aiAgentService.analyzeEquipmentStatus(equipmentId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("Analyze equipment failed", e);
            return Result.error("分析失败：" + e.getMessage());
        }
    }

    /**
     * 用户行为分析
     * GET /api/ai/agent/analyze-user/{userId}
     * 
     * @param userId 用户ID
     * @return 分析结果
     */
    @GetMapping("/analyze-user/{userId}")
    public Result<String> analyzeUser(@PathVariable Long userId) {
        log.info("Analyzing user: {}", userId);
        
        try {
            String response = aiAgentService.analyzeUserBehavior(userId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("Analyze user failed", e);
            return Result.error("分析失败：" + e.getMessage());
        }
    }

    /**
     * 智能问答
     * POST /api/ai/agent/qa
     * 
     * @param request 包含question字段的请求体
     * @return 答案
     */
    @PostMapping("/qa")
    public Result<String> questionAnswer(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        
        if (question == null || question.trim().isEmpty()) {
            return Result.error("问题不能为空");
        }
        
        log.info("Received question: {}", question);
        
        try {
            String response = aiAgentService.answerQuestion(question);
            return Result.success(response);
        } catch (Exception e) {
            log.error("Question answer failed", e);
            return Result.error("回答失败：" + e.getMessage());
        }
    }

    /**
     * 健康检查接口
     * GET /api/ai/agent/health
     * 
     * @return 健康状态
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        return Result.success(Map.of(
            "status", "UP",
            "service", "AI Agent Service",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
