package murach.gateway.model;

import java.util.Collections;
import java.util.List;

public class SqlResult {
    private final List<String> columns;
    private final List<List<String>> rows;
    private final int affectedRows;

    private SqlResult(List<String> columns, List<List<String>> rows, int affectedRows) {
        this.columns = columns;
        this.rows = rows;
        this.affectedRows = affectedRows;
    }

    public static SqlResult table(List<String> columns, List<List<String>> rows) {
        return new SqlResult(columns, rows, 0);
    }

    public static SqlResult update(int affectedRows) {
        return new SqlResult(Collections.emptyList(), Collections.emptyList(), affectedRows);
    }

    public boolean isQuery() {
        return !columns.isEmpty();
    }

    public List<String> getColumns() {
        return columns;
    }

    public List<List<String>> getRows() {
        return rows;
    }

    public int getAffectedRows() {
        return affectedRows;
    }
}
