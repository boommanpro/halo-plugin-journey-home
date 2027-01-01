package run.halo.journeyhome.service;

import java.util.List;
import org.springframework.web.server.ServerWebInputException;
import run.halo.journeyhome.extension.JourneyPageConfig;

/**
 * JourneyPageConfig 保存前的服务端校验（@Schema 注解仅用于文档，不参与运行时校验）。
 */
final class JourneyConfigValidator {

    private JourneyConfigValidator() {
    }

    /** 链接仅放行站内相对路径、# 锚点与 http(s)，拦截 javascript:/data: 等危险协议 */
    private static final String[] SAFE_URL_PREFIXES = {"/", "#", "http://", "https://"};

    /** 校验 spec；违规时抛 ServerWebInputException（由 WebFlux 统一映射为 400）。 */
    static void validate(JourneyPageConfig.Spec spec) {
        // 文本长度上限与 JourneyPageConfig 的 @Schema maxLength 保持一致
        checkText("siteName", spec.getSiteName(), 50);
        checkText("siteTagline", spec.getSiteTagline(), 100);
        checkText("topline", spec.getTopline(), 100);
        checkText("heroTitle", spec.getHeroTitle(), 100);
        checkText("heroSubtitle", spec.getHeroSubtitle(), 100);
        checkText("afterwordTitle", spec.getAfterwordTitle(), 100);
        checkText("afterwordText", spec.getAfterwordText(), 200);
        checkText("readingsTitle", spec.getReadingsTitle(), 50);
        checkText("mainTitle", spec.getMainTitle(), 30);
        checkText("mainSubtitle", spec.getMainSubtitle(), 50);
        checkText("mainSummary", spec.getMainSummary(), 200);
        checkUrl("avatarUrl", spec.getAvatarUrl(), 2048);
        checkUrl("mainUrl", spec.getMainUrl(), 200);
        checkPostCount(spec.getPostCount());
        checkCategorySlugs(spec.getCategorySlugs());
    }

    private static void checkText(String field, String value, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new ServerWebInputException(field + " 长度不能超过 " + maxLength);
        }
    }

    /** 非空链接先做长度校验，再按白名单前缀校验协议（前缀比较不区分大小写）。 */
    private static void checkUrl(String field, String value, int maxLength) {
        if (value == null || value.isEmpty()) {
            return;
        }
        checkText(field, value, maxLength);
        for (String prefix : SAFE_URL_PREFIXES) {
            if (value.regionMatches(true, 0, prefix, 0, prefix.length())) {
                return;
            }
        }
        throw new ServerWebInputException(field + " 仅支持站内路径、# 锚点或 http(s) 链接");
    }

    private static void checkPostCount(Integer postCount) {
        if (postCount != null && (postCount < 4 || postCount > 12)) {
            throw new ServerWebInputException("postCount 需在 4 到 12 之间");
        }
    }

    private static void checkCategorySlugs(List<String> categorySlugs) {
        if (categorySlugs == null) {
            return;
        }
        // 与 StreetService 的 CATEGORY_MAX、Console 面板的 8 个上限保持一致
        if (categorySlugs.size() > 8) {
            throw new ServerWebInputException("categorySlugs 最多 8 个");
        }
        for (String slug : categorySlugs) {
            if (slug != null && slug.length() > 200) {
                throw new ServerWebInputException("categorySlugs 单项长度不能超过 200");
            }
        }
    }
}
