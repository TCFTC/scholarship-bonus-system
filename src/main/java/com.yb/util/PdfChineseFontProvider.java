package com.yb.util;

import com.lowagie.text.Font;
import com.lowagie.text.pdf.BaseFont;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * 加载可用于 OpenPDF 的中文字体（Docker 系统字体或 classpath）。
 */
@Component
public class PdfChineseFontProvider {

    private volatile BaseFont cachedBaseFont;

    public BaseFont getBaseFont() throws IOException {
        if (cachedBaseFont != null) {
            return cachedBaseFont;
        }
        synchronized (this) {
            if (cachedBaseFont != null) {
                return cachedBaseFont;
            }
            cachedBaseFont = loadBaseFont();
            return cachedBaseFont;
        }
    }

    public Font font(float size, int style) throws IOException {
        return new Font(getBaseFont(), size, style);
    }

    private BaseFont loadBaseFont() throws IOException {
        List<String> candidates = new ArrayList<>();
        String envPath = System.getenv("TRANSCRIPT_PDF_FONT");
        if (StringUtils.isNotBlank(envPath)) {
            candidates.add(envPath.trim());
        }
        candidates.add("/usr/share/fonts/wqy-zenhei/wqy-zenhei.ttc");
        candidates.add("/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc");
        candidates.add("/usr/share/fonts/noto/NotoSansCJK-Regular.ttc");
        candidates.add("/usr/share/fonts/noto-cjk/NotoSansCJK-Regular.ttc");

        for (String path : candidates) {
            Path p = Path.of(path);
            if (Files.isRegularFile(p)) {
                String fontPath = p.toString();
                if (fontPath.toLowerCase().endsWith(".ttc")) {
                    fontPath = fontPath + ",0";
                }
                return BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            }
        }

        ClassPathResource resource = new ClassPathResource("fonts/NotoSansSC-Regular.otf");
        if (resource.exists()) {
            try (InputStream in = resource.getInputStream()) {
                byte[] bytes = in.readAllBytes();
                return BaseFont.createFont(
                        "NotoSansSC-Regular.otf",
                        BaseFont.IDENTITY_H,
                        BaseFont.EMBEDDED,
                        true,
                        bytes,
                        null);
            }
        }

        throw new IOException("未找到中文字体。请在 Docker 中安装 font-wqy-zenhei，"
                + "或将字体文件放到 src/main/resources/fonts/NotoSansSC-Regular.otf，"
                + "或设置环境变量 TRANSCRIPT_PDF_FONT 指向 .ttf/.otf/.ttc 文件");
    }
}
