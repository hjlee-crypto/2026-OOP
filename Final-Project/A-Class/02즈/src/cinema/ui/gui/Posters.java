package cinema.ui.gui;

import cinema.model.Movie;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 포스터 이미지 공급자.
 * 1) 실행 폴더의 posters/{posterKey}.png (또는 .jpg)가 있으면 그 이미지를 쓰고,
 * 2) 없으면 PosterTheme 로 직접 그린 포스터를 쓴다.
 */
final class Posters {
    private Posters() {
    }

    private static final Map<String, BufferedImage> CACHE = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> eldest) {
            return size() > 80;
        }
    };
    private static final Map<String, Optional<BufferedImage>> EXTERNAL = new HashMap<>();

    static BufferedImage get(Movie movie, int w, int h) {
        String key = movie.getPosterKey() + "|" + movie.getTitle() + "|" + w + "x" + h;
        BufferedImage cached = CACHE.get(key);
        if (cached == null) {
            cached = create(movie, w, h);
            CACHE.put(key, cached);
        }
        return cached;
    }

    private static BufferedImage create(Movie movie, int w, int h) {
        Optional<BufferedImage> external = EXTERNAL.computeIfAbsent(movie.getPosterKey(), Posters::loadExternal);
        if (external.isPresent()) {
            return cover(external.get(), w, h);
        }
        return PosterTheme.of(movie.getPosterKey()).render(movie.getTitle(), movie.getGenre(), w, h);
    }

    private static Optional<BufferedImage> loadExternal(String key) {
        for (String ext : new String[]{"png", "jpg", "jpeg"}) {
            Path p = Path.of("posters", key + "." + ext);
            if (Files.isRegularFile(p)) {
                try {
                    BufferedImage img = ImageIO.read(p.toFile());
                    if (img != null) {
                        return Optional.of(img);
                    }
                } catch (IOException ignored) {
                    // 읽지 못하면 자동 생성 포스터를 쓴다
                }
            }
        }
        return Optional.empty();
    }

    /** 비율을 유지하며 영역을 꽉 채우도록 확대/잘라내기 */
    private static BufferedImage cover(BufferedImage src, int w, int h) {
        int width = Math.max(1, w);
        int height = Math.max(1, h);
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double scale = Math.max(width / (double) src.getWidth(), height / (double) src.getHeight());
        int dw = (int) Math.round(src.getWidth() * scale);
        int dh = (int) Math.round(src.getHeight() * scale);
        g.drawImage(src, (width - dw) / 2, (height - dh) / 2, dw, dh, null);
        g.dispose();
        return out;
    }
}
