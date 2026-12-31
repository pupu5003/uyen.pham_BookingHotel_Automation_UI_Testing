import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;

import java.util.List;

/**
 * Trong file .cpt, Gauge đọc cả dòng kẻ |-----|-----| như một dòng dữ liệu.
 * Hàm này bỏ các dòng đó để bảng trong .spec và .cpt được xử lý giống nhau.
 */
public final class TableUtil {

    private TableUtil() {
    }

    public static List<TableRow> rows(Table table) {
        return table.getTableRows().stream()
                .filter(row -> !row.getCellValues().stream().allMatch(c -> c.trim().matches("-+")))
                .toList();
    }
}
