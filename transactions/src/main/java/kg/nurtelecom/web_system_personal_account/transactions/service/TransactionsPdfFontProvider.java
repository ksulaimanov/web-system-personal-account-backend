package kg.nurtelecom.web_system_personal_account.transactions.service;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import java.io.IOException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class TransactionsPdfFontProvider {

    private static final String REGULAR_FONT_PATH = "fonts/DejaVuSans.ttf";
    private static final String BOLD_FONT_PATH = "fonts/DejaVuSans-Bold.ttf";

    public PdfFont createRegularFont() throws IOException {
        return createFont(REGULAR_FONT_PATH);
    }

    public PdfFont createBoldFontOrFallback(PdfFont regularFont) {
        try {
            return createFont(BOLD_FONT_PATH);
        } catch (IOException ex) {
            return regularFont;
        }
    }

    private PdfFont createFont(String path) throws IOException {
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            throw new IOException("Font not found: " + path);
        }

        return PdfFontFactory.createFont(
                resource.getInputStream().readAllBytes(),
                PdfEncodings.IDENTITY_H,
                PdfFontFactory.EmbeddingStrategy.FORCE_EMBEDDED
        );
    }
}
