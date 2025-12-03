package org.example.yiqispringboot.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 设备实体
 */
@Data
@TableName("equipment")
public class Equipment implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 设备ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 设备名称
     */
    private String equipmentName;
    
    /**
     * 设备编号
     */
    private String equipmentCode;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 设备型号
     */
    private String model;
    
    /**
     * 生产厂家
     */
    private String manufacturer;
    
    /**
     * 制造国家
     */
    private String country;
    
    /**
     * 资产编号
     */
    private String assetNumber;
    
    /**
     * 主要规格及技术指标
     */
    private String specifications;
    
    /**
     * 主要功能及特色
     */
    private String features;
    
    /**
     * 主要附件及配置
     */
    private String accessories;
    
    /**
     * 购置日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 入网日期
     */
    private LocalDate installationDate;
    
    /**
     * 出厂日期
     */
    private LocalDate factoryDate;
    
    /**
     * 购置价格（元）
     */
    private BigDecimal purchasePrice;
    
    /**
     * 联系人
     */
    private String contactPerson;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    /**
     * 联系邮箱
     */
    private String contactEmail;
    
    /**
     * 放置地点
     */
    private String location;
    
    /**
     * 所属学院
     */
    private String college;
    
    /**
     * 资产负责人
     */
    private String responsiblePerson;
    
    /**
     * 设备状态：AVAILABLE可用,IN_USE使用中,MAINTENANCE维护中,FAULT故障,OFFLINE下线
     */
    private String status;
    
    /**
     * 是否共享：0否，1是
     */
    private Integer isShared;
    
    /**
     * 是否需要培训：0否，1是
     */
    private Integer needTraining;
    
    /**
     * 是否需要审批：0否，1是
     */
    private Integer needApproval;
    
    /**
     * 是否支持送样：0否，1是
     */
    private Integer supportSample;
    
    /**
     * 设备图片（JSON数组或单个URL）
     */
    private String images;
    
    /**
     * 使用说明文档URL
     */
    private String instructionUrl;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 预约次数
     */
    private Integer reservationCount;
    
    /**
     * 累计使用时长（小时）
     */
    private Integer usageTime;
    
    /**
     * 平均评分
     */
    private BigDecimal rating;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}






