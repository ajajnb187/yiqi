package org.example.yiqispringboot.ai.service;

import org.example.yiqispringboot.ai.tools.DatabaseQueryTools;
import org.example.yiqispringboot.ai.tools.EquipmentQueryTools;
import org.example.yiqispringboot.ai.tools.ReservationTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * AI智能体服务
 * 提供统一的AI交互接口，整合所有工具调用能力
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIAgentService {

    private final ChatClient chatClient;
    private final EquipmentQueryTools equipmentQueryTools;
    private final ReservationTools reservationTools;
    private final DatabaseQueryTools databaseQueryTools;

    /**
     * 通用AI问答接口
     * 自动调用合适的工具来回答问题或执行操作
     * 
     * @param userMessage 用户的问题或指令
     * @return AI的回复
     */
    public String chat(String userMessage) {
        log.info("AI Agent received message: {}", userMessage);
        
        try {
            String response = chatClient.prompt()
                .user(userMessage)
                .tools(equipmentQueryTools, reservationTools, databaseQueryTools)
                .call()
                .content();
            
            log.info("AI Agent response generated successfully");
            return response;
            
        } catch (Exception e) {
            log.error("AI Agent chat failed", e);
            return "抱歉，处理您的请求时出现错误：" + e.getMessage();
        }
    }

    /**
     * 设备智能推荐
     * 根据用户需求智能匹配和推荐设备
     * 
     * @param requirements 用户需求描述
     * @return 推荐结果
     */
    public String recommendEquipment(String requirements) {
        log.info("AI Agent equipment recommendation for: {}", requirements);
        
        String prompt = String.format(
            "用户需求：%s\n\n" +
            "请根据用户需求，搜索和推荐最合适的设备。" +
            "分析设备的功能、特性、评分等信息，给出专业的推荐理由。" +
            "如果有多个合适的设备，请按推荐程度排序。",
            requirements
        );
        
        return chat(prompt);
    }

    /**
     * 预约冲突检测和建议
     * 检查预约时间是否冲突，并推荐可用时段
     * 
     * @param equipmentId 设备ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 检测结果和建议
     */
    public String checkReservationConflict(Long equipmentId, String startTime, String endTime) {
        log.info("AI Agent checking reservation conflict for equipment: {}", equipmentId);
        
        String prompt = String.format(
            "请检查设备ID %d 在 %s 至 %s 时间段的预约情况。" +
            "如果有冲突，请推荐其他可用的时间段。" +
            "如果没有冲突，请告知用户可以预约。",
            equipmentId, startTime, endTime
        );
        
        return chat(prompt);
    }

    /**
     * 数据分析报告生成
     * 生成平台运营数据分析报告
     * 
     * @param analysisType 分析类型：overview(概览), equipment(设备), reservation(预约), user(用户)
     * @return 分析报告
     */
    public String generateAnalysisReport(String analysisType) {
        log.info("AI Agent generating analysis report: {}", analysisType);
        
        String prompt;
        switch (analysisType.toLowerCase()) {
            case "overview":
                prompt = "请生成平台整体运营数据概览报告，包括设备使用情况、预约情况、用户活跃度等关键指标。";
                break;
            case "equipment":
                prompt = "请分析设备使用情况，包括使用率排行、设备状态分布、各学院设备分布等，并给出优化建议。";
                break;
            case "reservation":
                prompt = "请分析预约数据，包括预约趋势、预约状态分布、完成率等，并分析存在的问题。";
                break;
            case "user":
                prompt = "请分析用户活跃度，包括活跃用户排行、用户预约习惯等，并提出提升用户参与度的建议。";
                break;
            default:
                prompt = "请生成一份全面的平台数据分析报告。";
        }
        
        return chat(prompt);
    }

    /**
     * 设备状态智能分析
     * 分析设备状态并给出维护建议
     * 
     * @param equipmentId 设备ID
     * @return 分析结果和建议
     */
    public String analyzeEquipmentStatus(Long equipmentId) {
        log.info("AI Agent analyzing equipment status: {}", equipmentId);
        
        String prompt = String.format(
            "请查询设备ID %d 的详细信息和使用情况，" +
            "分析设备的健康状态、使用频率、用户评价等，" +
            "并根据分析结果给出维护建议和优化建议。",
            equipmentId
        );
        
        return chat(prompt);
    }

    /**
     * 用户预约行为分析
     * 分析用户的预约习惯和行为模式
     * 
     * @param userId 用户ID
     * @return 分析结果
     */
    public String analyzeUserBehavior(Long userId) {
        log.info("AI Agent analyzing user behavior: {}", userId);
        
        String prompt = String.format(
            "请分析用户ID %d 的预约数据和行为模式，" +
            "包括预约频率、常用设备、预约完成率等，" +
            "并给出个性化的使用建议。",
            userId
        );
        
        return chat(prompt);
    }

    /**
     * 智能问答
     * 回答关于平台、设备、预约等相关问题
     * 
     * @param question 用户问题
     * @return 答案
     */
    public String answerQuestion(String question) {
        log.info("AI Agent answering question: {}", question);
        
        String systemPrompt = "你是梧州学院大型仪器设备共享平台的智能助手。" +
            "你可以帮助用户查询设备信息、检查预约情况、分析数据统计等。" +
            "请用专业、友好的语气回答用户的问题。" +
            "如果需要具体的数据，请使用可用的工具函数来获取信息。";
        
        try {
            String response = chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .tools(equipmentQueryTools, reservationTools, databaseQueryTools)
                .call()
                .content();
            
            return response;
            
        } catch (Exception e) {
            log.error("AI Agent answer question failed", e);
            return "抱歉，回答问题时出现错误：" + e.getMessage();
        }
    }

    /**
     * 流式对话（支持实时响应）
     * 
     * @param userMessage 用户消息
     * @return 流式响应
     */
    public reactor.core.publisher.Flux<String> chatStream(String userMessage) {
        log.info("AI Agent stream chat: {}", userMessage);
        
        try {
            return chatClient.prompt()
                .user(userMessage)
                .tools(equipmentQueryTools, reservationTools, databaseQueryTools)
                .stream()
                .content();
                
        } catch (Exception e) {
            log.error("AI Agent stream chat failed", e);
            return reactor.core.publisher.Flux.just("抱歉，处理您的请求时出现错误：" + e.getMessage());
        }
    }
}
