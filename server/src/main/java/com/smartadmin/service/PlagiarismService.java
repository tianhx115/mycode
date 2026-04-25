package com.smartadmin.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlagiarismService {
    private static final int HAMMING_THRESHOLD = 20;
    private static final double COSINE_THRESHOLD = 0.05;
    private static final int TOP_N_SIMILAR = 10;
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PlagiarismService.class);

    private static final Set<String> STOP_WORDS = new HashSet<>(
            Arrays.asList("的", "了", "和", "是", "在", "与", "及", "并", "对", "有", "为", "将",
                    "我", "你", "他", "她", "它", "们", "这", "那", "什", "么", "都", "也", "就",
                    "还", "又", "很", "会", "能", "要", "可", "以", "把", "被", "让", "给"));

    public long generateSimHash(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0L;
        }
        List<String> words = tokenize(text);
        if (words.isEmpty()) {
            return 0L;
        }
        int[] bits = new int[64];
        for (String word : words) {
            long hash = fnv1a64(word);
            int feature = calculateFeature(word);
            for (int i = 0; i < 64; i++) {
                long bit = (hash >>> i) & 1L;
                if (bit == 1L) {
                    bits[i] += feature;
                } else {
                    bits[i] -= feature;
                }
            }
        }
        long simHash = 0L;
        for (int i = 0; i < 64; i++) {
            if (bits[i] > 0) {
                simHash |= (1L << i);
            }
        }
        return simHash;
    }

    private int calculateFeature(String word) {
        return (int) Math.sqrt(word.length() * 1000);
    }

    public int calculateHammingDistance(long hash1, long hash2) {
        return Long.bitCount(hash1 ^ hash2);
    }

    public double calculateCosineSimilarity(String textA, String textB) {
        if (textA == null || textB == null || textA.trim().isEmpty() || textB.trim().isEmpty()) {
            return 0.0;
        }
        Map<String, Double> vectorA = buildTFIDFVector(textA);
        Map<String, Double> vectorB = buildTFIDFVector(textB);
        return cosineSimilarity(vectorA, vectorB);
    }

    private Map<String, Double> buildTFIDFVector(String text) {
        List<String> words = tokenize(text);
        if (words.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Integer> termFreq = new HashMap<>();
        for (String word : words) {
            termFreq.put(word, termFreq.getOrDefault(word, 0) + 1);
        }
        int maxFreq = Collections.max(termFreq.values());
        Map<String, Double> tfidf = new HashMap<>();
        for (Map.Entry<String, Integer> entry : termFreq.entrySet()) {
            double tf = 0.5 + 0.5 * entry.getValue() / (double) maxFreq;
            tfidf.put(entry.getKey(), tf);
        }
        return tfidf;
    }

    private double cosineSimilarity(Map<String, Double> vecA, Map<String, Double> vecB) {
        Set<String> allKeys = new HashSet<>(vecA.keySet());
        allKeys.addAll(vecB.keySet());
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (String key : allKeys) {
            double a = vecA.getOrDefault(key, 0.0);
            double b = vecB.getOrDefault(key, 0.0);
            dotProduct += a * b;
            normA += a * a;
            normB += b * b;
        }
        if (normA == 0 || normB == 0) {
            return 0.0;
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public List<Long> filterCandidates(long simHash, List<CandidateSubmission> candidates) {
        List<CandidateResult> results = new ArrayList<>();
        for (CandidateSubmission candidate : candidates) {
            int hammingDist = calculateHammingDistance(simHash, candidate.simHash);
            log.info("对比 {}: 海明距离={}, 阈值={}", candidate.studentName, hammingDist, HAMMING_THRESHOLD);
            if (hammingDist <= HAMMING_THRESHOLD) {
                results.add(new CandidateResult(candidate.submissionId, hammingDist, candidate.studentName));
            }
        }
        results.sort(Comparator.comparingInt(r -> r.hammingDistance));
        return results.stream()
                .limit(TOP_N_SIMILAR)
                .map(r -> r.submissionId)
                .collect(Collectors.toList());
    }

    public Map<Long, Double> detailedComparison(String sourceText, List<CandidateSubmission> candidates, List<Long> candidateIds) {
        Map<Long, Double> similarities = new HashMap<>();
        Set<Long> idSet = new HashSet<>(candidateIds);
        for (CandidateSubmission candidate : candidates) {
            if (idSet.contains(candidate.submissionId)) {
                double similarity = calculateCosineSimilarity(sourceText, candidate.content);
                if (similarity >= COSINE_THRESHOLD) {
                    similarities.put(candidate.submissionId, similarity);
                }
            }
        }
        return similarities;
    }

    public PlagiarismResult checkPlagiarism(String content, List<CandidateSubmission> existingSubmissions) {
        PlagiarismResult result = new PlagiarismResult();
        log.info("=== 查重开始 ===");
        log.info("待检测文本长度: {}", content != null ? content.length() : 0);
        log.info("已有提交数量: {}", existingSubmissions.size());
        if (content == null || content.trim().isEmpty() || existingSubmissions.isEmpty()) {
            log.info("快速返回: 文本为空或无已有提交");
            result.maxSimilarity = 0.0;
            return result;
        }
        long sourceSimHash = generateSimHash(content);
        log.info("源文本SimHash: {}", Long.toBinaryString(sourceSimHash));
        result.sourceSimHash = sourceSimHash;
        List<Long> candidateIds = filterCandidates(sourceSimHash, existingSubmissions);
        log.info("海明距离筛选后候选数量: {}", candidateIds.size());
        if (candidateIds.isEmpty()) {
            log.info("快速返回: 无候选");
            result.maxSimilarity = 0.0;
            return result;
        }
        Map<Long, Double> detailedSimilarities = detailedComparison(content, existingSubmissions, candidateIds);
        log.info("余弦相似度筛选后数量: {}", detailedSimilarities.size());
        if (detailedSimilarities.isEmpty()) {
            log.info("快速返回: 无相似");
            result.maxSimilarity = 0.0;
            return result;
        }
        for (Map.Entry<Long, Double> entry : detailedSimilarities.entrySet()) {
            CandidateSubmission candidate = existingSubmissions.stream()
                    .filter(c -> c.submissionId.equals(entry.getKey()))
                    .findFirst()
                    .orElse(null);
            if (candidate != null) {
                SimilarItem item = new SimilarItem();
                item.submissionId = entry.getKey();
                item.studentName = candidate.studentName;
                item.similarity = entry.getValue() * 100;
                result.similarItems.add(item);
                log.info("发现相似: studentName={}, similarity={}%", item.studentName, item.similarity);
                if (entry.getValue() > result.maxSimilarity) {
                    result.maxSimilarity = entry.getValue();
                }
            }
        }
        result.similarItems.sort((a, b) -> Double.compare(b.similarity, a.similarity));
        log.info("=== 查重完成, 最大相似度: {}% ===", result.maxSimilarity * 100);
        return result;
    }

    private List<String> tokenize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String clean = text.toLowerCase().replaceAll("[^\\u4e00-\\u9fa5a-z0-9]", " ");
        List<String> out = new ArrayList<>();
        // 处理中文：按字符分词
        for (char c : text.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS) {
                String charStr = String.valueOf(c);
                if (!STOP_WORDS.contains(charStr)) {
                    out.add(charStr);
                }
            }
        }
        // 处理英文和数字：按空格分词
        for (String s : clean.split("\\s+")) {
            if (!s.trim().isEmpty() && s.length() > 1 && !STOP_WORDS.contains(s)) {
                out.add(s);
            }
        }
        return out;
    }

    private long fnv1a64(String s) {
        long hash = 0xcbf29ce484222325L;
        for (char c : s.toCharArray()) {
            hash ^= c;
            hash *= 0x100000001b3L;
        }
        return hash;
    }

    public static class CandidateSubmission {
        public Long submissionId;
        public String content;
        public long simHash;
        public String studentName;

        public CandidateSubmission(Long submissionId, String content, long simHash, String studentName) {
            this.submissionId = submissionId;
            this.content = content;
            this.simHash = simHash;
            this.studentName = studentName;
        }
    }

    public static class CandidateResult {
        public Long submissionId;
        public int hammingDistance;
        public String studentName;

        public CandidateResult(Long submissionId, int hammingDistance, String studentName) {
            this.submissionId = submissionId;
            this.hammingDistance = hammingDistance;
            this.studentName = studentName;
        }
    }

    public static class SimilarItem {
        public Long submissionId;
        public String studentName;
        public double similarity;
    }

    public static class PlagiarismResult {
        public long sourceSimHash;
        public double maxSimilarity;
        public List<SimilarItem> similarItems = new ArrayList<>();
    }
}