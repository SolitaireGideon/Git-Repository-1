package com.sky.controller.admin;

import com.sky.result.Result;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/common")
public class CommonConfiguration {

    public Result<String> upload(MultipartFile file) {
       //TODO这里未来要设计一个和bucket有关的接口


        return Result.success();
    }
}
