package org.example.yiqispringboot.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.example.yiqispringboot.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;

/**
 * 文件上传Controller（参考Spring官方指南实现）
 */
@RestController
@RequestMapping("/file")
public class FileController {
    
    private final Path rootLocation;
    
    @Value("${app.upload.url-prefix}")
    private String urlPrefix;
    
    public FileController(@Value("${app.upload.location}") String location) {
        // 直接使用相对路径，不转换成绝对路径
        this.rootLocation = Paths.get(location);
        
        // 打印路径信息
        System.out.println("========================================");
        System.out.println("FileController 初始化:");
        System.out.println("  配置路径: " + location);
        System.out.println("  使用路径: " + this.rootLocation);
        System.out.println("========================================");
        
        // 初始化上传目录
        try {
            Files.createDirectories(this.rootLocation);
            System.out.println("✅ 上传目录创建成功: " + this.rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }
    
    /**
     * 上传文件（参考Spring官方指南实现）
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        
        try {
            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return Result.error("文件名不能为空");
            }
            
            // 获取文件扩展名
            String ext = FileUtil.extName(originalFilename);
            
            // 生成新的文件名（使用UUID避免重复）
            String newFilename = IdUtil.simpleUUID() + "." + ext;
            
            // 按日期创建子目录
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path dateDir = this.rootLocation.resolve(dateStr);
            
            // 创建目录（如果不存在）
            Files.createDirectories(dateDir);
            
            // 目标文件路径
            Path destinationFile = dateDir.resolve(newFilename);
            
            // 使用Files.copy保存文件（Spring官方推荐方式）
            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
            
            // 返回文件访问URL
            String fileUrl = urlPrefix + dateStr.replace("\\", "/") + "/" + newFilename;
            
            return Result.success("上传成功", fileUrl);
            
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传多个文件
     */
    @PostMapping("/upload/batch")
    public Result<String[]> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Result.error("文件不能为空");
        }
        
        String[] urls = new String[files.length];
        
        for (int i = 0; i < files.length; i++) {
            Result<String> result = upload(files[i]);
            if (result.getCode() == 200) {
                urls[i] = result.getData();
            } else {
                return Result.error("第" + (i + 1) + "个文件上传失败");
            }
        }
        
        return Result.success("上传成功", urls);
    }
}
