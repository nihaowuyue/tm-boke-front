package com.blog.service;

import com.blog.common.Db;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @file 敏感词过滤服务
 * @desc 从 sensitive_word 表加载词库，对评论内容做子串模糊匹配并替换为可配置的文本
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@Service
public class SensitiveWordService {

    @Autowired
    private Db db;

    /** 配置键：敏感词替换文本 */
    private static final String CONFIG_REPLACEMENT = "sensitive_replacement";
    /** 默认替换文本 */
    private static final String DEFAULT_REPLACEMENT = "***";

    /**
     * 对文本做敏感词模糊匹配替换，命中任意词即替换为配置的文本
     * @param content 原始文本
     * @return 替换后的文本
     * @example filter("赌博广告") -> "***广告"
     */
    public String filter(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        List<String> words = words();
        if (words.isEmpty()) {
            return content;
        }
        String replacement = replacement();
        String result = content;
        for (String word : words) {
            if (!word.isEmpty()) {
                result = result.replace(word, replacement);
            }
        }
        return result;
    }

    /**
     * 读取替换文本，未配置时使用 ***
     * @return 替换文本
     */
    public String replacement() {
        Map<String, Object> row = db.one("SELECT config_value FROM site_config WHERE config_key = ?", CONFIG_REPLACEMENT);
        String value = row == null || row.get("configValue") == null ? "" : String.valueOf(row.get("configValue"));
        return value.isEmpty() ? DEFAULT_REPLACEMENT : value;
    }

    /** 加载词库并按长度降序排列，避免短词先替换破坏长词匹配 */
    private List<String> words() {
        List<String> words = new ArrayList<>();
        for (Map<String, Object> row : db.list("SELECT word FROM sensitive_word")) {
            String word = row.get("word") == null ? "" : String.valueOf(row.get("word")).trim();
            if (!word.isEmpty()) {
                words.add(word);
            }
        }
        words.sort(Comparator.comparingInt(String::length).reversed());
        return words;
    }
}
