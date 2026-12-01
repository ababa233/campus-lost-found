package com.campus.lostfound.service;

import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 智能配对引擎：把一条「寻物启事」与所有「失物招领」做多维相似度打分，
 * 反过来也成立。纯 Java 实现，不依赖任何外部 AI 服务，便于课堂讲解算法。
 *
 * <p>评分维度（满分 100）：分类 28 + 文本特征 40 + 地点 22 + 时间 10。</p>
 */
@Service
public class MatchService {

    /** 无语义的高频双字组合，避免误判。 */
    private static final Set<String> STOP_GRAMS = Set.of(
            "一个", "一把", "一张", "这个", "那个", "已经", "可以", "我们", "物品", "东西",
            "放在", "交至", "校内", "左右", "以及", "并且", "由于", "如果", "进行", "表示");

    private final ItemRepository itemRepository;

    public MatchService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    /**
     * 为指定信息寻找最相似的候选记录。
     */
    @Transactional(readOnly = true)
    public List<MatchResult> findMatches(Item target, int limit) {
        if (target == null || target.getStatus() == ItemStatus.RETURNED) {
            return List.of();
        }
        ItemType opposite = target.getType() == ItemType.LOST ? ItemType.FOUND : ItemType.LOST;
        List<Item> candidates = itemRepository.findByTypeAndIdNot(opposite, target.getId());

        List<MatchResult> results = new ArrayList<>();
        for (Item candidate : candidates) {
            if (candidate.getStatus() == ItemStatus.RETURNED) {
                continue;
            }
            MatchResult result = evaluate(target, candidate);
            if (result.getScore() >= 35) {
                results.add(result);
            }
        }
        results.sort(Comparator.comparingInt(MatchResult::getScore).reversed());
        return results.size() > limit ? results.subList(0, limit) : results;
    }

    /**
     * 配对总览：每条未归还的寻物启事，附上它的最佳候选。
     */
    @Transactional(readOnly = true)
    public List<PairView> overview(int topPerItem) {
        List<PairView> views = new ArrayList<>();
        List<Item> lostList = itemRepository.findByTypeOrderByCreatedAtDesc(ItemType.LOST);
        for (Item lost : lostList) {
            if (lost.getStatus() == ItemStatus.RETURNED) {
                continue;
            }
            List<MatchResult> matches = findMatches(lost, topPerItem);
            views.add(new PairView(lost, matches));
        }
        return views;
    }

    /** 配对总览视图：一条寻物启事 + 它的候选列表。 */
    public static class PairView {
        private final Item item;
        private final List<MatchResult> matches;

        public PairView(Item item, List<MatchResult> matches) {
            this.item = item;
            this.matches = matches;
        }

        public Item getItem() {
            return item;
        }

        public List<MatchResult> getMatches() {
            return matches;
        }

        public boolean isMatched() {
            return matches != null && !matches.isEmpty();
        }

        public int getBestScore() {
            return isMatched() ? matches.get(0).getScore() : 0;
        }
    }

    // ------------------------------------------------------------------
    // 打分实现
    // ------------------------------------------------------------------

    private MatchResult evaluate(Item a, Item b) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        // 1) 分类一致
        boolean sameCategory = a.getCategory() != null && b.getCategory() != null
                && a.getCategory().getId().equals(b.getCategory().getId());
        if (sameCategory) {
            score += 28;
            reasons.add("同属「" + a.getCategory().getName() + "」");
        }

        // 2) 文本特征重合度
        Set<String> tokensA = tokens(text(a));
        Set<String> tokensB = tokens(text(b));
        double jaccard = jaccard(tokensA, tokensB);
        int textScore = (int) Math.round(Math.min(1.0, jaccard * 3.2) * 40);
        score += textScore;
        List<String> common = commonGrams(tokens(a.getTitle()), tokens(b.getTitle()), a.getTitle());
        if (common.isEmpty()) {
            common = commonGrams(tokensA, tokensB, text(a));
        }
        if (textScore >= 12 && !common.isEmpty()) {
            reasons.add("特征重合：" + String.join("、", common));
        }

        // 3) 地点相关度
        int locationScore = locationScore(a.getLocation(), b.getLocation());
        score += locationScore;
        if (locationScore >= 9) {
            reasons.add(a.getLocation().equals(b.getLocation())
                    ? "同一地点：" + a.getLocation()
                    : "地点相关：" + a.getLocation() + " ↔ " + b.getLocation());
        }

        // 4) 时间接近程度
        long hours = hoursBetween(a, b);
        int timeScore = hours <= 6 ? 10 : hours <= 24 ? 8 : hours <= 72 ? 5 : hours <= 168 ? 3 : 0;
        score += timeScore;
        if (timeScore >= 3) {
            reasons.add("时间接近：" + (hours < 24 ? hours + " 小时" : (hours / 24) + " 天"));
        }

        score = Math.min(score, 100);
        return new MatchResult(
                b.getId(),
                b.getTitle(),
                b.getCategory() == null ? "📦" : b.getCategory().getIcon(),
                b.getLocation(),
                b.getEventDateText(),
                b.getStatus().getLabel(),
                b.getStatus().getCssClass(),
                score,
                reasons.size() > 3 ? reasons.subList(0, 3) : reasons);
    }

    private String text(Item item) {
        String desc = item.getDescription() == null ? "" : item.getDescription();
        return item.getTitle() + " " + desc;
    }

    /** 中文按 2-gram 切分，英文/数字保留完整词。 */
    private Set<String> tokens(String text) {
        if (text == null || text.isBlank()) {
            return Set.of();
        }
        String cleaned = text.replaceAll("[^\\p{IsHan}A-Za-z0-9]", " ");
        Set<String> out = new LinkedHashSet<>();
        for (String seg : cleaned.split("\\s+")) {
            if (seg.isBlank()) {
                continue;
            }
            if (seg.matches("[A-Za-z0-9]+")) {
                if (seg.length() >= 2) {
                    out.add(seg.toLowerCase());
                }
                continue;
            }
            String han = seg.replaceAll("[^\\p{IsHan}]", "");
            if (han.length() == 1) {
                out.add(han);
                continue;
            }
            for (int i = 0; i + 2 <= han.length(); i++) {
                String gram = han.substring(i, i + 2);
                if (!STOP_GRAMS.contains(gram)) {
                    out.add(gram);
                }
            }
        }
        return out;
    }

    private double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0;
        }
        Set<String> inter = new HashSet<>(a);
        inter.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return union.isEmpty() ? 0 : (double) inter.size() / union.size();
    }

    /**
     * 取两边共有的中文 2-gram，并做"去重叠"处理：
     * 相邻位置重叠的 gram（如"白色""色无""无线"）只保留不重叠的那一个，
     * 使匹配理由读起来像正常的词而不是碎片。
     */
    private List<String> commonGrams(Set<String> a, Set<String> b, String source) {
        Set<String> inter = new LinkedHashSet<>(a);
        inter.retainAll(b);
        if (inter.isEmpty()) {
            return List.of();
        }
        List<String> ordered = new ArrayList<>(inter);
        ordered.sort((x, y) -> {
            int ix = source.indexOf(x);
            int iy = source.indexOf(y);
            return Integer.compare(ix < 0 ? Integer.MAX_VALUE : ix, iy < 0 ? Integer.MAX_VALUE : iy);
        });

        List<String> picked = new ArrayList<>();
        int lastPos = -10;
        for (String gram : ordered) {
            int pos = source.indexOf(gram);
            if (pos < 0) {
                continue;
            }
            if (pos > lastPos + 1) {
                picked.add(gram);
                lastPos = pos;
            }
            if (picked.size() >= 3) {
                break;
            }
        }
        return picked.isEmpty() ? ordered.subList(0, Math.min(3, ordered.size())) : picked;
    }

    /**
     * 地点相关度：完全相同 22 分，互相包含 18 分，主干词相同 14 分，同区 9 分。
     */
    private int locationScore(String a, String b) {
        if (a == null || b == null) {
            return 0;
        }
        String x = a.replaceAll("\\s", "");
        String y = b.replaceAll("\\s", "");
        if (x.isEmpty() || y.isEmpty()) {
            return 0;
        }
        if (x.equals(y)) {
            return 22;
        }
        if (x.contains(y) || y.contains(x)) {
            return 18;
        }
        String kx = locationKey(x);
        String ky = locationKey(y);
        if (!kx.isEmpty() && kx.equals(ky)) {
            return 14;
        }
        if (kx.length() >= 2 && ky.length() >= 2 && kx.substring(0, 2).equals(ky.substring(0, 2))) {
            return 9;
        }
        return 0;
    }

    private String locationKey(String location) {
        return location.replaceAll("(号楼|楼|层|区|旁|附近|西侧|东侧|南侧|北侧|门口|大厅|教室|座位|一侧|排|号)", "");
    }

    private long hoursBetween(Item a, Item b) {
        if (a.getEventDate() == null || b.getEventDate() == null) {
            return Long.MAX_VALUE;
        }
        return Math.abs(Duration.between(a.getEventDate(), b.getEventDate()).toHours());
    }
}
