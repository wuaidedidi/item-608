package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查控制器
 */
@RestController
public class HealthController {
    
    @GetMapping("/api/health")
    public ApiResponse<String> health() {
        return ApiResponse.success("服务运行正常", "UP");
    }
}
