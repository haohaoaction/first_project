package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Value("${file.upload-dir:static/avatars/}")
    private String uploadDir;

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        try {
            String projectRoot = System.getProperty("user.dir");
            String normalizedUploadDir = uploadDir == null ? "" : uploadDir;
            normalizedUploadDir = normalizedUploadDir.replace("/", File.separator).replace("\\", File.separator);
            if (!normalizedUploadDir.endsWith(File.separator)) {
                normalizedUploadDir = normalizedUploadDir + File.separator;
            }
            String staticPath = projectRoot + File.separator + normalizedUploadDir;
            
            File directory = new File(staticPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null) {
                int dot = originalFilename.lastIndexOf(".");
                if (dot >= 0 && dot < originalFilename.length() - 1) {
                    extension = originalFilename.substring(dot);
                }
            }
            if (extension.isEmpty()) {
                String contentType = file.getContentType();
                if ("image/png".equalsIgnoreCase(contentType)) {
                    extension = ".png";
                } else if ("image/jpeg".equalsIgnoreCase(contentType) || "image/jpg".equalsIgnoreCase(contentType)) {
                    extension = ".jpg";
                }
            }
            String newFilename = UUID.randomUUID().toString() + extension;

            File dest = new File(directory, newFilename);
            file.transferTo(dest);

            String scheme = request.getScheme();
            String serverName = request.getServerName();
            int serverPort = request.getServerPort();
            String contextPath = request.getContextPath();
            
            String url = scheme + "://" + serverName + ":" + serverPort + contextPath + "/static/avatars/" + newFilename;
            
            return Result.success("上传成功", url);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
