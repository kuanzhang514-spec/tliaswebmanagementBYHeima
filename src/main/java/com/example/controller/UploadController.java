package com.example.controller;

import com.example.pojo.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@RestController
public class UploadController {
    /**
     * 上传文件 - 参数名file
     */
    private static final String UPLOAD_DIR = "D:\\java\\tlias-web-management\\src\\main\\uploadImages"; //上传来的文件保存到本地的哪里

    @PostMapping("/upload")
    //参数名和参数名保持一致
    public Result upload(MultipartFile file) throws Exception {
        if (!file.isEmpty()) {
            String originalFilename = file.getOriginalFilename(); // 原始的文件名
            String extName = originalFilename.substring(originalFilename.lastIndexOf(".")); //获取文件名的后缀
            String uniqueFileName = UUID.randomUUID().toString().replace("-", "") + extName; //新的随机的文件名
            File targetFile = new File(UPLOAD_DIR + "\\" + uniqueFileName); ///完整的文件保存路径
            file.transferTo(targetFile);  //保存文件

            // 获取绝对路径
            String absolutePath = targetFile.getAbsolutePath();

            System.out.println("文件已保存至：" + absolutePath);

            // 返回绝对路径给前端
            return Result.success(absolutePath);
        } else {
            return Result.error("就是错了");
        }
    }
}


/*
* @PostMapping("/upload")
public Result upload(MultipartFile file) {
        // 获取原始文件名并生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extName = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFileName = UUID.randomUUID().toString().replace("-", "") + extName;

        // 构造目标文件
        File targetFile = new File(dir, uniqueFileName);

        // 保存文件
        file.transferTo(targetFile);

        // 获取绝对路径
        String absolutePath = targetFile.getAbsolutePath();

        System.out.println("文件已保存至：" + absolutePath);

        // 返回绝对路径给前端
        return Result.success(absolutePath);

    } catch (Exception e) {
        e.printStackTrace();
        return Result.error("文件上传失败：" + e.getMessage());
    }
}*/









