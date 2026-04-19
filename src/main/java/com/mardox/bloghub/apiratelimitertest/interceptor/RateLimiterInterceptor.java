package com.mardox.bloghub.apiratelimitertest.interceptor;

import com.mardox.bloghub.apiratelimitertest.model.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class RateLimiterInterceptor implements HandlerInterceptor {

    private Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private final Integer CAPACITY = 5;
    private final Long REFILL_INTERVAL = 10000l; // 10 sec

    // per-user stats
    private Map<String,Integer> totalRequest = new ConcurrentHashMap<>();
    private Map<String,Integer> allowedRequests = new ConcurrentHashMap<>();
    private Map<String,Integer> blockedRequest = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();

// 🔥 ONLY limit test API
        if (!path.equals("/api/test")) {
            return true;
        }

        String user = request.getRemoteAddr();
        Long currentTime = System.currentTimeMillis();

        totalRequest.putIfAbsent(user,0);
        allowedRequests.putIfAbsent(user,0);
        blockedRequest.putIfAbsent(user,0);

        totalRequest.put(user,totalRequest.get(user)+1);

        buckets.putIfAbsent(user,new Bucket(CAPACITY,currentTime));
        Bucket bucket = buckets.get(user);

        // refill logic
        Long timePassed = currentTime - bucket.getLastRefillTime();
        Integer tokensToAdd = (int) (timePassed/REFILL_INTERVAL);

        if(tokensToAdd > 0) {
            bucket.setTokens(Math.min(CAPACITY, bucket.getTokens() + tokensToAdd));
            bucket.setLastRefillTime(
                    bucket.getLastRefillTime() + (tokensToAdd * REFILL_INTERVAL)
            );
        }

        //check tokens
        if(bucket.getTokens() > 0){
            bucket.setTokens(bucket.getTokens()-1);
            System.out.println(bucket.getTokens());
            allowedRequests.put(user,allowedRequests.get(user)+1);
            return true;
        }else{
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Too Many Requests");
            blockedRequest.put(user,blockedRequest.get(user)+1);
            return false;
        }

    }

    public Map<String,Object> getUserStats(String user){
        Map<String,Object> stats = new HashMap<>();
        stats.put("total",totalRequest.getOrDefault(user,0));
        stats.put("allowed",allowedRequests.getOrDefault(user,0));
        stats.put("blocked",blockedRequest.getOrDefault(user,0));
        Bucket bucket = buckets.get(user);
        stats.put("tokensLeft",(bucket!=null)?bucket.getTokens():0);
        return stats;
    }

    public Map<String,Map<String,Object>> getAllStats(){
        return totalRequest.keySet().stream().collect(
                Collectors.toMap(
                        user-> user,
                        user-> getUserStats(user)
                )
        );
    }
}
