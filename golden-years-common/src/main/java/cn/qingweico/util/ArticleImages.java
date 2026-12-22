package cn.qingweico.util;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Range;
import org.jsoup.parser.Parser;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class ArticleImages {
    private static final Pattern IMG_TAG = Pattern.compile("<img\\b", Pattern.CASE_INSENSITIVE);

    private ArticleImages() {
    }

    public static String mediaUrl(String baseUrl, String fileId) {
        return baseUrl.trim().replaceFirst("/+$", "") + "/fs/media/" + fileId;
    }

    public static boolean isTemporary(String src) {
        if (src == null) return false;
        String value = src.stripLeading();
        return value.regionMatches(true, 0, "data:", 0, 5)
                || value.regionMatches(true, 0, "blob:", 0, 5)
                || value.regionMatches(true, 0, "file:", 0, 5);
    }

    public record InlineImage(int start, int end, String src) {
    }

    // 记录属性值的原始位置, 迁移时不重新序列化正文, 也不会改动代码示例或注释 
    public static List<InlineImage> inlineImages(String html) {
        if (html == null || !IMG_TAG.matcher(html).find()) return List.of();
        var document = Parser.htmlParser().setTrackPosition(true).parseInput(html, "");
        List<InlineImage> images = new ArrayList<>();
        for (Element img : document.select("img[src]")) {
            String src = img.attr("src").strip();
            if (isTemporary(src)) {
                Range range = img.attributes().sourceRange("src").valueRange();
                images.add(new InlineImage(range.start().pos(), range.end().pos(), src));
            }
        }
        return images;
    }
}
