package run.halo.journeyhome.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ServerWebInputException;
import run.halo.journeyhome.extension.JourneyPageConfig;

class JourneyConfigValidatorTest {

    private static JourneyPageConfig.Spec spec() {
        return new JourneyPageConfig.Spec();
    }

    @Test
    void defaultSpecShouldPass() {
        assertDoesNotThrow(() -> JourneyConfigValidator.validate(spec()));
    }

    @Test
    void nullFieldsShouldPass() {
        var spec = spec();
        spec.setSiteName(null);
        spec.setAvatarUrl(null);
        spec.setMainUrl(null);
        spec.setPostCount(null);
        spec.setCategorySlugs(null);
        assertDoesNotThrow(() -> JourneyConfigValidator.validate(spec));
    }

    @Test
    void oversizeTextShouldFailWithFieldName() {
        var spec = spec();
        spec.setSiteName("长".repeat(51));
        var error = assertThrows(ServerWebInputException.class,
            () -> JourneyConfigValidator.validate(spec));
        assertTrue(error.getMessage().contains("siteName"));
    }

    @Test
    void maxLengthTextShouldPass() {
        var spec = spec();
        spec.setMainSummary("字".repeat(200));
        spec.setHeroTitle("题".repeat(100));
        assertDoesNotThrow(() -> JourneyConfigValidator.validate(spec));
    }

    @Test
    void dangerousUrlShouldFail() {
        for (String url : List.of(
            "javascript:alert(1)",
            "JavaScript:alert(1)",
            "data:text/html,<script>",
            "vbscript:msgbox",
            " javascript:alert(1)")) {
            var spec = spec();
            spec.setMainUrl(url);
            var error = assertThrows(ServerWebInputException.class,
                () -> JourneyConfigValidator.validate(spec), url);
            assertTrue(error.getMessage().contains("mainUrl"), url);
        }
    }

    @Test
    void safeUrlsShouldPass() {
        var spec = spec();
        spec.setMainUrl("/about");
        spec.setAvatarUrl("#top");
        assertDoesNotThrow(() -> JourneyConfigValidator.validate(spec));

        spec.setMainUrl("https://example.com/page");
        spec.setAvatarUrl("HTTP://example.com/a.png");
        assertDoesNotThrow(() -> JourneyConfigValidator.validate(spec));
    }

    @Test
    void oversizeUrlShouldFail() {
        var spec = spec();
        spec.setMainUrl("/about" + "x".repeat(200));
        assertThrows(ServerWebInputException.class, () -> JourneyConfigValidator.validate(spec));
    }

    @Test
    void postCountOutOfRangeShouldFail() {
        for (Integer count : List.of(3, 13)) {
            var spec = spec();
            spec.setPostCount(count);
            assertThrows(ServerWebInputException.class,
                () -> JourneyConfigValidator.validate(spec), String.valueOf(count));
        }
        var spec = spec();
        spec.setPostCount(4);
        assertDoesNotThrow(() -> JourneyConfigValidator.validate(spec));
    }

    @Test
    void tooManyCategorySlugsShouldFail() {
        var spec = spec();
        spec.setCategorySlugs(List.of("a", "b", "c", "d", "e", "f", "g", "h", "i"));
        assertThrows(ServerWebInputException.class, () -> JourneyConfigValidator.validate(spec));
    }

    @Test
    void oversizeSlugShouldFail() {
        var spec = spec();
        spec.setCategorySlugs(List.of("x".repeat(201)));
        assertThrows(ServerWebInputException.class, () -> JourneyConfigValidator.validate(spec));
    }
}
