package com.example.controller;

import cn.hutool.core.io.FileUtil;
import com.example.common.Result;
import com.example.exception.CustomException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/*
處理文件相關接口
 */
@RestController
@RequestMapping("/files")
public class FileController {
    // 獲取當前項目的根路徑
    // 文件上傳的目錄的路徑
    private static final String filePath = System.getProperty("user.dir") + "/files";
    /*
    文件上傳接口
     */
    @PostMapping("/upload")
    public Result upload(MultipartFile file) {   // 文件流形式接受前端發送來的文件
        String originalFilename = file.getOriginalFilename();  // xxx.png
        if (!FileUtil.isDirectory(filePath)) {  // 如果目錄不存在 需先創建目錄
            FileUtil.mkdir(filePath);  // 創建一個files 目錄
        }
        // 提供文件存儲的完整路徑
        // 給文件名加一個唯一的標識，也可以用UUID
        String fileName = System.currentTimeMillis() + "_" + originalFilename;
        String realPath = filePath + "/" + fileName;  // 完整的文件路徑
        try {
            FileUtil.writeBytes(file.getBytes(), realPath);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500", "文件下載失敗");
        }
        // 返回一個網路連接 http://local:8080/filews/download/xxxx.jpg
        String url = "http://localhost:8080/files/download/" + fileName;
        return Result.success(url);
    }
    /*
    文件下載接口 @param fileName, @Param response
     */
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) {
        try{
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));  // 設置文件名字編碼
            response.setContentType("application/octet-stream");  // 設置下載的響應頭
            OutputStream os = response.getOutputStream();
            String realPath = filePath + "/" + fileName;  // 完整的文件路徑
            // 獲取到文件的字節數組
            byte [] bytes = FileUtil.readBytes(realPath);
            os.write(bytes);
            os.flush();
            os.close();
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500", "文件下載失敗");
        }
    }
}
