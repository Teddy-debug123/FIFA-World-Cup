package com.javaee.bbs.controller;

import com.javaee.bbs.entity.User;
import com.javaee.bbs.service.AvatarAutoReplaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/avatar")
public class AvatarController {

    @Autowired
    private AvatarAutoReplaceService avatarAutoReplaceService;

    @GetMapping("/replace/{userId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> replaceAvatar(@PathVariable int userId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            AvatarAutoReplaceService.AvatarReplaceResult replaceResult = 
                    avatarAutoReplaceService.replaceUserAvatar(userId);
            
            if (replaceResult.isSuccess()) {
                result.put("success", true);
                result.put("message", replaceResult.getMessage());
                result.put("user", replaceResult.getUser());
                result.put("matchKey", replaceResult.getMatchResult().getMatchKey());
                result.put("matchScore", replaceResult.getMatchResult().getScore());
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", replaceResult.getMessage());
                return ResponseEntity.ok(result);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "服务器内部错误: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping("/replace/all")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> replaceAllAvatars() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            avatarAutoReplaceService.replaceAllAvatarsAsync();
            
            result.put("success", true);
            result.put("message", "批量头像替换任务已启动，正在后台处理中...");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量替换启动失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping("/match/{userId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> matchAvatar(@PathVariable int userId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            User user = avatarAutoReplaceService.getUserById(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return ResponseEntity.ok(result);
            }
            
            AvatarAutoReplaceService.AvatarMatchResult matchResult = 
                    avatarAutoReplaceService.matchAvatar(user.getUsername(), user.getEmail());
            
            result.put("success", true);
            result.put("userId", userId);
            result.put("username", user.getUsername());
            result.put("matchKey", matchResult.getMatchKey());
            result.put("matchScore", matchResult.getScore());
            result.put("suggestedAvatar", matchResult.getAvatarUrl());
            result.put("searchQuery", matchResult.getSearchQuery());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "匹配失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping("/network/check")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkNetwork() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean available = avatarAutoReplaceService.isNetworkAvailable();
            result.put("success", true);
            result.put("networkAvailable", available);
            result.put("message", available ? "网络连接正常" : "网络连接异常");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("networkAvailable", false);
            result.put("message", "网络检测失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping("/ai/generate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> generateAiAvatar(@RequestParam String prompt) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String avatarUrl = avatarAutoReplaceService.generateAiAvatar(prompt);
            
            result.put("success", true);
            result.put("message", "AI头像生成成功");
            result.put("avatarUrl", avatarUrl);
            return ResponseEntity.ok(result);
        } catch (AvatarAutoReplaceService.AvatarDownloadException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "AI生成失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    @GetMapping("/download")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> downloadAvatar(
            @RequestParam String url, 
            @RequestParam(defaultValue = "0") int userId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String localUrl = avatarAutoReplaceService.downloadAndSaveAvatar(url, userId);
            
            result.put("success", true);
            result.put("message", "头像下载成功");
            result.put("avatarUrl", localUrl);
            return ResponseEntity.ok(result);
        } catch (AvatarAutoReplaceService.AvatarDownloadException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "下载失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
}