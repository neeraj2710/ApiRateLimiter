package com.mardox.bloghub.apiratelimitertest.controller;

import com.mardox.bloghub.apiratelimitertest.interceptor.RateLimiterInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StatsController {

    private RateLimiterInterceptor interceptor;

    @Autowired
    public StatsController(RateLimiterInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String,Object>> getUserStats(HttpServletRequest request){
        return ResponseEntity.ok(interceptor.getUserStats(request.getRemoteAddr()));
    }

    @GetMapping("/stats/all")
    public ResponseEntity<Map<String,Map<String,Object>>> getAllStats(){
        return ResponseEntity.ok(interceptor.getAllStats());
    }

}
