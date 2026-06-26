package com.javaee.bbs.service;

import com.javaee.bbs.dao.UserMapper;
import com.javaee.bbs.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AvatarAutoReplaceService {

    private static final Logger logger = LoggerFactory.getLogger(AvatarAutoReplaceService.class);

    @Autowired
    private UserMapper userMapper;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Value("${bbs.path.upload}")
    private String uploadPath;

    private ExecutorService executorService;
    private Map<String, AvatarMatchRule> matchRules;
    private List<String> defaultAvatars;

    @PostConstruct
    public void init() {
        executorService = Executors.newFixedThreadPool(4);
        initMatchRules();
        initDefaultAvatars();
        logger.info("头像自动替换服务初始化完成");
    }

    private void initMatchRules() {
        matchRules = new LinkedHashMap<>();

        matchRules.put("messi", new AvatarMatchRule(
                Arrays.asList("梅西", "messi", "lionel", "里奥"),
                "https://img.icons8.com/fluency/96/lionel-messi.png",
                "Lionel Messi football player",
                100
        ));

        matchRules.put("ronaldo", new AvatarMatchRule(
                Arrays.asList("c罗", "ronaldo", "克里斯蒂亚诺", "cr7"),
                "https://img.icons8.com/fluency/96/cristiano-ronaldo.png",
                "Cristiano Ronaldo football player",
                100
        ));

        matchRules.put("mbappe", new AvatarMatchRule(
                Arrays.asList("姆巴佩", "mbappe", "基利安"),
                "https://img.icons8.com/fluency/96/man-standing.png",
                "Kylian Mbappe football player",
                90
        ));

        matchRules.put("haaland", new AvatarMatchRule(
                Arrays.asList("哈兰德", "haaland", "埃尔林"),
                "https://img.icons8.com/fluency/96/man-standing.png",
                "Erling Haaland football player",
                90
        ));

        matchRules.put("neymar", new AvatarMatchRule(
                Arrays.asList("内马尔", "neymar"),
                "https://img.icons8.com/fluency/96/man-standing.png",
                "Neymar football player",
                85
        ));

        matchRules.put("argentina", new AvatarMatchRule(
                Arrays.asList("阿根廷", "argentina", "蓝白"),
                "https://img.icons8.com/color/96/argentina.png",
                "Argentina football fan",
                80
        ));

        matchRules.put("france", new AvatarMatchRule(
                Arrays.asList("法国", "france", "高卢"),
                "https://img.icons8.com/color/96/france.png",
                "France football fan",
                80
        ));

        matchRules.put("brazil", new AvatarMatchRule(
                Arrays.asList("巴西", "brazil", "桑巴"),
                "https://img.icons8.com/color/96/brazil.png",
                "Brazil football fan",
                80
        ));

        matchRules.put("spain", new AvatarMatchRule(
                Arrays.asList("西班牙", "spain"),
                "https://img.icons8.com/color/96/spain.png",
                "Spain football fan",
                75
        ));

        matchRules.put("germany", new AvatarMatchRule(
                Arrays.asList("德国", "germany"),
                "https://img.icons8.com/color/96/germany.png",
                "Germany football fan",
                75
        ));

        matchRules.put("portugal", new AvatarMatchRule(
                Arrays.asList("葡萄牙", "portugal"),
                "https://img.icons8.com/color/96/portugal.png",
                "Portugal football fan",
                75
        ));

        matchRules.put("england", new AvatarMatchRule(
                Arrays.asList("英格兰", "england", "三狮"),
                "https://img.icons8.com/color/96/great-britain.png",
                "England football fan",
                75
        ));

        matchRules.put("barcelona", new AvatarMatchRule(
                Arrays.asList("巴萨", "巴塞罗那", "barcelona"),
                "https://img.icons8.com/color/96/soccer-ball.png",
                "Barcelona football club fan",
                70
        ));

        matchRules.put("realmadrid", new AvatarMatchRule(
                Arrays.asList("皇马", "皇家马德里", "realmadrid"),
                "https://img.icons8.com/color/96/soccer-ball.png",
                "Real Madrid football club fan",
                70
        ));

        matchRules.put("manutd", new AvatarMatchRule(
                Arrays.asList("曼联", "manutd"),
                "https://img.icons8.com/color/96/soccer-ball.png",
                "Manchester United fan",
                70
        ));

        matchRules.put("mancity", new AvatarMatchRule(
                Arrays.asList("曼城", "mancity"),
                "https://img.icons8.com/color/96/soccer-ball.png",
                "Manchester City fan",
                70
        ));

        matchRules.put("coach", new AvatarMatchRule(
                Arrays.asList("教练", "瓜迪奥拉", "克洛普", "guardiola", "klopp"),
                "https://img.icons8.com/fluency/96/businessman.png",
                "Football coach portrait",
                65
        ));

        matchRules.put("tactic", new AvatarMatchRule(
                Arrays.asList("战术", "阵型", "tactic", "formation"),
                "https://img.icons8.com/color/96/strategy-board.png",
                "Football tactic board",
                60
        ));

        matchRules.put("worldcup", new AvatarMatchRule(
                Arrays.asList("世界杯", "worldcup", "大力神"),
                "https://img.icons8.com/color/96/trophy.png",
                "FIFA World Cup trophy",
                70
        ));

        matchRules.put("player", new AvatarMatchRule(
                Arrays.asList("球员", "player", "球星"),
                "https://img.icons8.com/fluency/96/football-player.png",
                "Football player cartoon",
                50
        ));
    }

    private void initDefaultAvatars() {
        defaultAvatars = Arrays.asList(
                "https://img.icons8.com/color/96/user-male-circle.png",
                "https://img.icons8.com/color/96/user-female-circle.png",
                "https://img.icons8.com/fluency/96/football-player.png",
                "https://img.icons8.com/color/96/star.png",
                "https://img.icons8.com/color/96/trophy.png",
                "https://img.icons8.com/color/96/soccer-ball.png"
        );
    }

    public boolean isNetworkAvailable() {
        try {
            URL url = new URL("https://www.baidu.com");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(5000);
            conn.setRequestMethod("HEAD");
            int responseCode = conn.getResponseCode();
            return responseCode >= 200 && responseCode < 400;
        } catch (Exception e) {
            logger.warn("网络连接检测失败: {}", e.getMessage());
            return false;
        }
    }

    public AvatarMatchResult matchAvatar(String username, String email) {
        String combinedText = (username + " " + email).toLowerCase();
        AvatarMatchResult bestMatch = null;
        int bestScore = 0;

        for (Map.Entry<String, AvatarMatchRule> entry : matchRules.entrySet()) {
            AvatarMatchRule rule = entry.getValue();
            int score = calculateMatchScore(combinedText, rule);

            if (score > bestScore) {
                bestScore = score;
                bestMatch = new AvatarMatchResult(
                        entry.getKey(),
                        rule.getAvatarUrl(),
                        rule.getSearchQuery(),
                        score,
                        rule.getKeywords()
                );
            }
        }

        if (bestMatch != null && bestScore >= 30) {
            return bestMatch;
        }

        return new AvatarMatchResult(
                "default",
                getRandomDefaultAvatar(),
                "football fan avatar",
                0,
                Collections.emptyList()
        );
    }

    private int calculateMatchScore(String text, AvatarMatchRule rule) {
        int score = 0;
        for (String keyword : rule.getKeywords()) {
            String lowerKeyword = keyword.toLowerCase();
            if (text.contains(lowerKeyword)) {
                int occurrences = countOccurrences(text, lowerKeyword);
                score += occurrences * (rule.getBaseScore() / 10);

                Pattern pattern = Pattern.compile("\\b" + Pattern.quote(lowerKeyword) + "\\b", Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(text);
                if (matcher.find()) {
                    score += rule.getBaseScore() / 5;
                }
            }
        }
        return score;
    }

    private int countOccurrences(String text, String keyword) {
        int count = 0;
        int lastIndex = 0;
        while ((lastIndex = text.indexOf(keyword, lastIndex)) != -1) {
            count++;
            lastIndex += keyword.length();
        }
        return count;
    }

    private String getRandomDefaultAvatar() {
        Random random = new Random();
        return defaultAvatars.get(random.nextInt(defaultAvatars.size()));
    }

    public String downloadAndSaveAvatar(String avatarUrl, int userId) throws AvatarDownloadException {
        if (!isNetworkAvailable()) {
            throw new AvatarDownloadException("网络不可用，无法下载头像");
        }

        try {
            URL url = new URL(avatarUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new AvatarDownloadException("HTTP请求失败，状态码: " + responseCode);
            }

            String contentType = conn.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new AvatarDownloadException("不是有效的图片内容");
            }

            String extension = getFileExtension(contentType);
            String fileName = "avatar_" + userId + "_" + System.currentTimeMillis() + extension;
            String filePath = uploadPath + "/" + fileName;

            File file = new File(filePath);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            try (InputStream in = conn.getInputStream();
                 OutputStream out = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

            String accessUrl = contextPath + "/upload/" + fileName;
            logger.info("头像下载成功: userId={}, url={}", userId, accessUrl);
            return accessUrl;

        } catch (IOException e) {
            throw new AvatarDownloadException("头像下载失败: " + e.getMessage(), e);
        }
    }

    private String getFileExtension(String contentType) {
        switch (contentType) {
            case "image/png": return ".png";
            case "image/jpeg": return ".jpg";
            case "image/jpg": return ".jpg";
            case "image/gif": return ".gif";
            default: return ".png";
        }
    }

    public String generateAiAvatar(String prompt) throws AvatarDownloadException {
        if (!isNetworkAvailable()) {
            throw new AvatarDownloadException("网络不可用，无法生成AI头像");
        }

        String encodedPrompt = null;
        try {
            encodedPrompt = java.net.URLEncoder.encode(
                    prompt + " high quality, simple, clean background, 96x96 png icon style, football theme",
                    "UTF-8"
            );
        } catch (UnsupportedEncodingException e) {
            throw new AvatarDownloadException("Prompt编码失败", e);
        }

        String apiUrl = "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=" + encodedPrompt + "&image_size=square";

        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new AvatarDownloadException("AI头像生成失败，状态码: " + responseCode);
            }

            String contentType = conn.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new AvatarDownloadException("AI返回的不是有效图片");
            }

            String extension = getFileExtension(contentType);
            String fileName = "ai_avatar_" + System.currentTimeMillis() + extension;
            String filePath = uploadPath + "/" + fileName;

            File file = new File(filePath);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            try (InputStream in = conn.getInputStream();
                 OutputStream out = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

            String accessUrl = contextPath + "/upload/" + fileName;
            logger.info("AI头像生成成功: prompt={}, url={}", prompt, accessUrl);
            return accessUrl;

        } catch (IOException e) {
            throw new AvatarDownloadException("AI头像生成失败: " + e.getMessage(), e);
        }
    }

    public AvatarReplaceResult replaceUserAvatar(int userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return AvatarReplaceResult.failure("用户不存在");
        }

        try {
            AvatarMatchResult matchResult = matchAvatar(user.getUsername(), user.getEmail());
            logger.info("用户头像匹配结果: userId={}, username={}, matchKey={}, score={}",
                    userId, user.getUsername(), matchResult.getMatchKey(), matchResult.getScore());

            String newAvatarUrl;

            if (matchResult.getScore() >= 60) {
                try {
                    newAvatarUrl = downloadAndSaveAvatar(matchResult.getAvatarUrl(), userId);
                } catch (AvatarDownloadException e) {
                    logger.warn("下载预设头像失败，尝试AI生成: {}", e.getMessage());
                    newAvatarUrl = generateAiAvatar(matchResult.getSearchQuery());
                }
            } else {
                newAvatarUrl = generateAiAvatar(matchResult.getSearchQuery());
            }

            int updateResult = userMapper.updateHeaderUrl(userId, newAvatarUrl);
            if (updateResult > 0) {
                user.setHeaderUrl(newAvatarUrl);
                logger.info("用户头像替换成功: userId={}, newUrl={}", userId, newAvatarUrl);
                return AvatarReplaceResult.success(user, matchResult);
            } else {
                return AvatarReplaceResult.failure("数据库更新失败");
            }

        } catch (AvatarDownloadException e) {
            logger.error("头像替换失败: userId={}, error={}", userId, e.getMessage());
            return AvatarReplaceResult.failure(e.getMessage());
        } catch (Exception e) {
            logger.error("头像替换发生未知错误: userId={}", userId, e);
            return AvatarReplaceResult.failure("系统异常: " + e.getMessage());
        }
    }

    public void replaceAllAvatarsAsync() {
        executorService.submit(() -> {
            try {
                List<User> users = getAllUsers();
                int successCount = 0;
                int failCount = 0;

                for (User user : users) {
                    try {
                        AvatarReplaceResult result = replaceUserAvatar(user.getId());
                        if (result.isSuccess()) {
                            successCount++;
                        } else {
                            failCount++;
                        }
                        Thread.sleep(500);
                    } catch (Exception e) {
                        logger.error("批量替换头像失败: userId={}, error={}", user.getId(), e.getMessage());
                        failCount++;
                    }
                }

                logger.info("批量头像替换完成: 成功={}, 失败={}, 总计={}", successCount, failCount, users.size());

            } catch (Exception e) {
                logger.error("批量头像替换任务异常", e);
            }
        });
    }

    private List<User> getAllUsers() {
        return userMapper.selectAll();
    }

    public User getUserById(int userId) {
        return userMapper.selectById(userId);
    }

    public void shutdown() {
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
            }
        }
    }

    public static class AvatarMatchRule {
        private List<String> keywords;
        private String avatarUrl;
        private String searchQuery;
        private int baseScore;

        public AvatarMatchRule(List<String> keywords, String avatarUrl, String searchQuery, int baseScore) {
            this.keywords = keywords;
            this.avatarUrl = avatarUrl;
            this.searchQuery = searchQuery;
            this.baseScore = baseScore;
        }

        public List<String> getKeywords() { return keywords; }
        public String getAvatarUrl() { return avatarUrl; }
        public String getSearchQuery() { return searchQuery; }
        public int getBaseScore() { return baseScore; }
    }

    public static class AvatarMatchResult {
        private String matchKey;
        private String avatarUrl;
        private String searchQuery;
        private int score;
        private List<String> matchedKeywords;

        public AvatarMatchResult(String matchKey, String avatarUrl, String searchQuery, int score, List<String> matchedKeywords) {
            this.matchKey = matchKey;
            this.avatarUrl = avatarUrl;
            this.searchQuery = searchQuery;
            this.score = score;
            this.matchedKeywords = matchedKeywords;
        }

        public String getMatchKey() { return matchKey; }
        public String getAvatarUrl() { return avatarUrl; }
        public String getSearchQuery() { return searchQuery; }
        public int getScore() { return score; }
        public List<String> getMatchedKeywords() { return matchedKeywords; }
    }

    public static class AvatarReplaceResult {
        private boolean success;
        private String message;
        private User user;
        private AvatarMatchResult matchResult;

        private AvatarReplaceResult(boolean success, String message, User user, AvatarMatchResult matchResult) {
            this.success = success;
            this.message = message;
            this.user = user;
            this.matchResult = matchResult;
        }

        public static AvatarReplaceResult success(User user, AvatarMatchResult matchResult) {
            return new AvatarReplaceResult(true, "头像替换成功", user, matchResult);
        }

        public static AvatarReplaceResult failure(String message) {
            return new AvatarReplaceResult(false, message, null, null);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
        public AvatarMatchResult getMatchResult() { return matchResult; }
    }

    public static class AvatarDownloadException extends Exception {
        public AvatarDownloadException(String message) {
            super(message);
        }

        public AvatarDownloadException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}