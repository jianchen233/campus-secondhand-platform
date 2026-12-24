package org.example.test_fin.controller;

import org.example.test_fin.common.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/files")
public class FileController {
    @Value("${app.upload-dir}") private String uploadDir;
    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new BusinessException(400, "文件不能为空");
        if (file.getSize() > 5 * 1024 * 1024) throw new BusinessException(400, "图片不能超过5MB");
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!ALLOWED.contains(ext)) throw new BusinessException(400, "仅支持 jpg、png、webp、gif 图片");
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) throw new BusinessException(400, "文件类型不正确");
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize().resolve("goods");
        Files.createDirectories(dir);
        String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        file.transferTo(dir.resolve(name).toFile());
        Map<String, String> data = new LinkedHashMap<>(); data.put("url", "/uploads/goods/" + name);
        return Result.ok(data);
    }
}