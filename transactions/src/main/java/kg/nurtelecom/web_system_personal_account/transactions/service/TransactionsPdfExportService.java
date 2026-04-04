package kg.nurtelecom.web_system_personal_account.transactions.service;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionsPdfExportService {

    private static final int DEFAULT_RANGE_DAYS = 90;

    private static final Color TEXT_PRIMARY = ColorConstants.BLACK;
    private static final Color TEXT_SECONDARY = new DeviceRgb(90, 90, 90);
    private static final Color BORDER_COLOR = new DeviceRgb(180, 180, 180);
    private static final Color HEADER_BACKGROUND = new DeviceRgb(245, 245, 245);
    private static final Color ROW_ALT_BACKGROUND = new DeviceRgb(250, 250, 250);
    private static final Color POSITIVE = new DeviceRgb(46, 125, 50);
    private static final Color NEGATIVE = new DeviceRgb(211, 47, 47);

    private final TransactionsService transactionsService;
    private final TransactionsPdfFontProvider fontProvider;

}
