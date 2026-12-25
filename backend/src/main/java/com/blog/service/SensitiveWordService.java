package com.blog.service;

import com.blog.common.Db;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * @file 敏感词过滤服务
 * @desc 基于 Aho-Corasick 自动机对评论内容做 O(n) 多模式模糊匹配，替换为可配置文本
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 2.0.0
 */
@Service
public class SensitiveWordService {

    @Autowired
    private Db db;

    /** 配置键：敏感词替换文本 */
    private static final String CONFIG_REPLACEMENT = "sensitive_replacement";
    /** 默认替换文本 */
    private static final String DEFAULT_REPLACEMENT = "***";
    /** 词库签名分隔符，不在正常词语中出现 */
    private static final String SIG_SEP = "\u0000";

    /** 缓存的自动机，按词库签名失效重建 */
    private volatile Automaton cached;
    /** 当前自动机对应的词库签名 */
    private volatile String cachedSignature = "";

    /**
     * 启动时预热自动机，避免首条评论触发构建
     * @return void
     */
    @PostConstruct
    public void warmUp() {
        automaton();
    }

    /**
     * 对文本做敏感词模糊匹配替换，一次扫描完成，命中任意词即替换为配置文本
     * @param content 原始文本
     * @return 替换后的文本
     * @example filter("赌博广告") -> "***广告"
     */
    public String filter(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        Automaton ac = automaton();
        if (ac == null) {
            return content;
        }
        return ac.replace(content, replacement());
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

    /**
     * 取得当前词库对应的自动机；词库变更时通过签名比对重建（双检锁）
     * @return 自动机，词库为空返回 null
     */
    private Automaton automaton() {
        List<String> words = words();
        if (words.isEmpty()) {
            cached = null;
            cachedSignature = "";
            return null;
        }
        String signature = signature(words);
        if (cached != null && cachedSignature.equals(signature)) {
            return cached;
        }
        synchronized (this) {
            if (cached == null || !cachedSignature.equals(signature)) {
                cached = build(words);
                cachedSignature = signature;
            }
            return cached;
        }
    }

    /** 加载词库，空词与重复词剔除 */
    private List<String> words() {
        List<String> words = new ArrayList<>();
        for (Map<String, Object> row : db.list("SELECT word FROM sensitive_word")) {
            String word = row.get("word") == null ? "" : String.valueOf(row.get("word")).trim();
            if (!word.isEmpty()) {
                words.add(word);
            }
        }
        return words;
    }

    /**
     * 生成与顺序无关的词库签名，用于判断缓存是否需要重建
     * @param words 词库
     * @return 签名字符串
     */
    private String signature(List<String> words) {
        List<String> sorted = new ArrayList<>(words);
        Collections.sort(sorted);
        return String.join(SIG_SEP, sorted);
    }

    /**
     * 构建 Aho-Corasick 自动机：Trie 树 + fail 失败指针 + 输出继承
     * 输出继承把 fail 链上的最长匹配长度下传到当前节点，使长词优先且单节点 O(1) 判定命中长度
     * @param words 词库
     * @return 构建完成的自动机
     */
    private Automaton build(List<String> words) {
        Automaton ac = new Automaton();
        for (String word : words) {
            Node cur = ac.root;
            for (int i = 0; i < word.length(); i++) {
                cur = cur.next.computeIfAbsent(word.charAt(i), k -> new Node());
            }
            cur.matchLen = Math.max(cur.matchLen, word.length());
        }

        Queue<Node> queue = new ArrayDeque<>();
        for (Node child : ac.root.next.values()) {
            child.fail = ac.root;
            child.maxMatchLen = child.matchLen;
            queue.offer(child);
        }
        while (!queue.isEmpty()) {
            Node cur = queue.poll();
            for (Map.Entry<Character, Node> entry : cur.next.entrySet()) {
                char c = entry.getKey();
                Node child = entry.getValue();
                Node fail = cur.fail;
                while (fail != ac.root && !fail.next.containsKey(c)) {
                    fail = fail.fail;
                }
                child.fail = fail.next.containsKey(c) ? fail.next.get(c) : ac.root;
                // 输出继承：当前节点可命中的最长词 = 自身结尾词与 fail 链最长词取大
                child.maxMatchLen = Math.max(child.matchLen, child.fail.maxMatchLen);
                queue.offer(child);
            }
        }
        return ac;
    }

    /** AC 自动机节点 */
    private static final class Node {
        /** 字符转移表 */
        final Map<Character, Node> next = new HashMap<>();
        /** 失败指针，失配时跳转到的最长可复用后缀状态 */
        Node fail;
        /** 以本节点结尾的最长词长度 */
        int matchLen;
        /** 含 fail 链继承后，本状态可命中的最长词长度 */
        int maxMatchLen;
    }

    /** Aho-Corasick 自动机，一次线性扫描完成全部模式串匹配与替换 */
    private static final class Automaton {
        final Node root = new Node();

        /**
         * 两阶段 O(n) 最长匹配替换：
         * 1) 单趟 AC 扫描，沿 fail 指针转移，用 bestEnd[start] 记录每个起点能命中的最长终点
         * 2) 再线性输出，命中起点直接跳到其最长终点，天然实现长词优先与不重叠替换
         * @param text 原始文本
         * @param replacement 替换文本
         * @return 替换后的文本
         */
        String replace(String text, String replacement) {
            int n = text.length();
            int[] bestEnd = new int[n + 1];
            Arrays.fill(bestEnd, -1);
            Node state = root;
            for (int i = 0; i < n; i++) {
                char c = text.charAt(i);
                while (state != root && !state.next.containsKey(c)) {
                    state = state.fail;
                }
                state = state.next.getOrDefault(c, root);
                int len = state.maxMatchLen;
                if (len > 0) {
                    int start = i - len + 1;
                    if (i + 1 > bestEnd[start]) {
                        bestEnd[start] = i + 1;
                    }
                }
            }
            StringBuilder out = new StringBuilder(n);
            int i = 0;
            while (i < n) {
                int end = bestEnd[i];
                if (end > i) {
                    out.append(replacement);
                    i = end;
                } else {
                    out.append(text.charAt(i));
                    i++;
                }
            }
            return out.toString();
        }
    }
}
