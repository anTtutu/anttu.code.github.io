package com.anttu.data.dict.service.impl;

import com.anttu.data.dict.config.DataDictConnectionGuard;
import com.anttu.data.dict.constant.DataDictConstant;
import com.anttu.data.dict.service.DataDictService;
import com.anttu.data.dict.vo.ColumnVo;
import com.anttu.data.dict.vo.DataBaseInfoVo;
import com.anttu.data.dict.vo.DataDictExportFileVo;
import com.anttu.data.dict.vo.ExportDataVo;
import com.anttu.data.dict.vo.TableVo;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 描述
 *
 * @ClassName：DataDictServiceImpl
 * @Description：数据字典 mvc service 实现类
 * @author：Anttu
 * @Date：25/11/2022 17:42
 */
@Service
public class DataDictServiceImpl implements DataDictService {
    @Resource
    private DataDictConnectionGuard connectionGuard;

    private static final List<String> SUPPORTED_DB_TYPES = Arrays.asList(
            DataDictConstant.DataBaseType.MYSQL,
            DataDictConstant.DataBaseType.ORACLE,
            DataDictConstant.DataBaseType.POSTGRESQL,
            DataDictConstant.DataBaseType.SQLSERVER,
            DataDictConstant.DataBaseType.CLICKHOUSE,
            DataDictConstant.DataBaseType.SQLITE
    );

    private static final List<String> SUPPORTED_EXPORT_TYPES = Arrays.asList(
            DataDictConstant.ExportFileType.EXCEL,
            DataDictConstant.ExportFileType.WORD,
            DataDictConstant.ExportFileType.MARKDOWN,
            DataDictConstant.ExportFileType.HTML
    );

    @Override
    public ExportDataVo query(DataBaseInfoVo dataBaseInfoVo) {
        String dbType = normalizeDbType(dataBaseInfoVo);
        validateRequest(dataBaseInfoVo, dbType);

        try (HikariDataSource dataSource = buildDataSource(dataBaseInfoVo, dbType);
             Connection connection = dataSource.getConnection()) {
            return loadDataDictionary(connection, dataBaseInfoVo, dbType);
        } catch (SQLException e) {
            throw new IllegalStateException("数据库连接或查询失败: " + e.getMessage(), e);
        }
    }

    @Override
    public DataDictExportFileVo export(DataBaseInfoVo dataBaseInfoVo) {
        ExportDataVo data = query(dataBaseInfoVo);
        // 根据includeTables过滤
        filterByIncludeTables(data, dataBaseInfoVo.getIncludeTables());
        String exportType = normalizeExportType(dataBaseInfoVo.getExportFormatType());
        return renderExportFile(data, exportType);
    }

    @Override
    public boolean testConnection(DataBaseInfoVo dataBaseInfoVo) {
        String dbType = normalizeDbType(dataBaseInfoVo);
        try {
            validateRequest(dataBaseInfoVo, dbType);
            try (HikariDataSource dataSource = buildDataSource(dataBaseInfoVo, dbType);
                 Connection connection = dataSource.getConnection()) {
                return connection.isValid(5);
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getHtmlPage() {
        return generateHtmlPage();
    }

    private void filterByIncludeTables(ExportDataVo data, List<String> includeTables) {
        if (includeTables == null || includeTables.isEmpty() || data.getTableList() == null) {
            return;
        }
        // 转换为小写进行不区分大小写的匹配
        List<String> lowerIncludeTables = includeTables.stream()
                .map(String::toLowerCase)
                .collect(java.util.stream.Collectors.toList());

        List<TableVo> filteredTables = new ArrayList<>();
        Map<String, List<ColumnVo>> filteredColumnMap = new LinkedHashMap<>();

        for (TableVo table : data.getTableList()) {
            if (lowerIncludeTables.contains(table.getTableName().toLowerCase())) {
                filteredTables.add(table);
                if (data.getTable2ColumnMap() != null) {
                    filteredColumnMap.put(table.getTableName(), data.getTable2ColumnMap().get(table.getTableName()));
                }
            }
        }

        data.setTableList(filteredTables);
        data.setTable2ColumnMap(filteredColumnMap);
    }

    private void validateRequest(DataBaseInfoVo req, String dbType) {
        if (!StringUtils.hasText(dbType) || !SUPPORTED_DB_TYPES.contains(dbType)) {
            throw new IllegalArgumentException("dbType 非法，支持类型: " + String.join(",", SUPPORTED_DB_TYPES));
        }
        if (!StringUtils.hasText(req.getUrl())) {
            throw new IllegalArgumentException("url 不能为空");
        }

        if (DataDictConstant.DataBaseType.SQLITE.equals(dbType)) {
            validateSqlitePath(req.getUrl());
        } else {
            connectionGuard.validateHost(req.getUrl());
            if (!StringUtils.hasText(req.getPort())) {
                throw new IllegalArgumentException("port 不能为空");
            }
            if (!req.getPort().matches("\\d+")) {
                throw new IllegalArgumentException("port 必须为数字");
            }
            int port = Integer.parseInt(req.getPort());
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("port 必须在 1-65535 之间");
            }
            if (!StringUtils.hasText(req.getDatabaseName())) {
                throw new IllegalArgumentException("databaseName 不能为空");
            }
            if (!StringUtils.hasText(req.getUserName())) {
                throw new IllegalArgumentException("userName 不能为空");
            }
            if (req.getPassword() == null) {
                throw new IllegalArgumentException("password 不能为空");
            }
        }
        if (StringUtils.hasText(req.getExportFormatType()) && !SUPPORTED_EXPORT_TYPES.contains(req.getExportFormatType().toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("exportFormatType 非法，支持类型: " + String.join(",", SUPPORTED_EXPORT_TYPES));
        }
    }

    private void validateSqlitePath(String path) {
        String normalized = path;
        if (normalized.startsWith("jdbc:sqlite:")) {
            normalized = normalized.substring("jdbc:sqlite:".length());
        }
        if (normalized.contains("\0")) {
            throw new IllegalArgumentException("sqlite 路径非法");
        }
    }

    private String normalizeDbType(DataBaseInfoVo req) {
        return req.getDbType() == null ? "" : req.getDbType().trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeExportType(String exportType) {
        if (!StringUtils.hasText(exportType)) {
            return DataDictConstant.ExportFileType.MARKDOWN;
        }
        return exportType.trim().toLowerCase(Locale.ROOT);
    }

    private HikariDataSource buildDataSource(DataBaseInfoVo req, String dbType) {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName(resolveDriverClassName(dbType));
        config.setJdbcUrl(buildJdbcUrl(req, dbType));
        if (!DataDictConstant.DataBaseType.SQLITE.equals(dbType)) {
            config.setUsername(req.getUserName());
            config.setPassword(req.getPassword());
        }
        config.setPoolName("data-dict-" + dbType + "-" + System.currentTimeMillis());
        config.setMaximumPoolSize(3);
        config.setMinimumIdle(0);
        config.setConnectionTimeout(10000);
        config.setIdleTimeout(30000);
        config.setMaxLifetime(60000);
        config.setValidationTimeout(5000);
        config.setConnectionTestQuery(resolveTestQuery(dbType));
        return new HikariDataSource(config);
    }

    private String buildJdbcUrl(DataBaseInfoVo req, String dbType) {
        switch (dbType) {
            case DataDictConstant.DataBaseType.MYSQL:
                return String.format(
                        "jdbc:mysql://%s:%s/%s?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=UTC&nullCatalogMeansCurrent=true&useInformationSchema=true",
                        req.getUrl(), req.getPort(), req.getDatabaseName()
                );
            case DataDictConstant.DataBaseType.ORACLE:
                return String.format("jdbc:oracle:thin:@//%s:%s/%s", req.getUrl(), req.getPort(), req.getDatabaseName());
            case DataDictConstant.DataBaseType.POSTGRESQL:
                return String.format("jdbc:postgresql://%s:%s/%s", req.getUrl(), req.getPort(), req.getDatabaseName());
            case DataDictConstant.DataBaseType.SQLSERVER:
                return String.format("jdbc:sqlserver://%s:%s;databaseName=%s", req.getUrl(), req.getPort(), req.getDatabaseName());
            case DataDictConstant.DataBaseType.CLICKHOUSE:
                return String.format("jdbc:clickhouse://%s:%s/%s", req.getUrl(), req.getPort(), req.getDatabaseName());
            case DataDictConstant.DataBaseType.SQLITE:
                if (req.getUrl().startsWith("jdbc:sqlite:")) {
                    return req.getUrl();
                }
                return "jdbc:sqlite:" + req.getUrl();
            default:
                throw new IllegalArgumentException("不支持的 dbType: " + dbType);
        }
    }

    private String resolveDriverClassName(String dbType) {
        switch (dbType) {
            case DataDictConstant.DataBaseType.MYSQL:
                return "com.mysql.cj.jdbc.Driver";
            case DataDictConstant.DataBaseType.ORACLE:
                return "oracle.jdbc.OracleDriver";
            case DataDictConstant.DataBaseType.POSTGRESQL:
                return "org.postgresql.Driver";
            case DataDictConstant.DataBaseType.SQLSERVER:
                return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            case DataDictConstant.DataBaseType.CLICKHOUSE:
                return "com.clickhouse.jdbc.ClickHouseDriver";
            case DataDictConstant.DataBaseType.SQLITE:
                return "org.sqlite.JDBC";
            default:
                throw new IllegalArgumentException("不支持的 dbType: " + dbType);
        }
    }

    private String resolveTestQuery(String dbType) {
        if (DataDictConstant.DataBaseType.ORACLE.equals(dbType)) {
            return "SELECT 1 FROM DUAL";
        }
        return "SELECT 1";
    }

    private ExportDataVo loadDataDictionary(Connection connection, DataBaseInfoVo req, String dbType) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();

        String catalog = resolveCatalog(connection, req, dbType);
        String schemaPattern = resolveSchemaPattern(connection, req, dbType);

        List<TableVo> tables = queryTables(metaData, catalog, schemaPattern, dbType);
        Map<String, List<ColumnVo>> table2ColumnMap = new LinkedHashMap<>();
        for (TableVo table : tables) {
            table2ColumnMap.put(table.getTableName(), queryColumns(metaData, catalog, schemaPattern, table.getTableName()));
        }

        ExportDataVo result = new ExportDataVo();
        result.setDatabaseName(resolveDatabaseName(connection, req));
        result.setTableList(tables);
        result.setTable2ColumnMap(table2ColumnMap);
        return result;
    }

    private String resolveDatabaseName(Connection connection, DataBaseInfoVo req) throws SQLException {
        if (StringUtils.hasText(req.getDatabaseName())) {
            return req.getDatabaseName();
        }
        if (StringUtils.hasText(connection.getCatalog())) {
            return connection.getCatalog();
        }
        if (StringUtils.hasText(connection.getSchema())) {
            return connection.getSchema();
        }
        return "database";
    }

    private String resolveCatalog(Connection connection, DataBaseInfoVo req, String dbType) throws SQLException {
        if (DataDictConstant.DataBaseType.ORACLE.equals(dbType) || DataDictConstant.DataBaseType.SQLITE.equals(dbType)) {
            return null;
        }
        if (StringUtils.hasText(connection.getCatalog())) {
            return connection.getCatalog();
        }
        return StringUtils.hasText(req.getDatabaseName()) ? req.getDatabaseName() : null;
    }

    private String resolveSchemaPattern(Connection connection, DataBaseInfoVo req, String dbType) throws SQLException {
        if (DataDictConstant.DataBaseType.MYSQL.equals(dbType)
                || DataDictConstant.DataBaseType.CLICKHOUSE.equals(dbType)
                || DataDictConstant.DataBaseType.SQLITE.equals(dbType)) {
            return null;
        }

        if (DataDictConstant.DataBaseType.ORACLE.equals(dbType)) {
            return StringUtils.hasText(req.getUserName()) ? req.getUserName().toUpperCase(Locale.ROOT) : null;
        }

        if (StringUtils.hasText(connection.getSchema())) {
            return connection.getSchema();
        }

        if (DataDictConstant.DataBaseType.POSTGRESQL.equals(dbType)) {
            return "public";
        }
        if (DataDictConstant.DataBaseType.SQLSERVER.equals(dbType)) {
            return "dbo";
        }
        return null;
    }

    private List<TableVo> queryTables(DatabaseMetaData metaData, String catalog, String schemaPattern, String dbType) throws SQLException {
        List<TableVo> tables = new ArrayList<>();
        try (ResultSet rs = metaData.getTables(catalog, schemaPattern, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                if (!StringUtils.hasText(tableName)) {
                    continue;
                }
                if (DataDictConstant.DataBaseType.SQLITE.equals(dbType) && tableName.startsWith("sqlite_")) {
                    continue;
                }
                TableVo table = new TableVo();
                table.setTableName(tableName);
                table.setTableComment(defaultString(rs.getString("REMARKS")));
                tables.add(table);
            }
        }
        tables.sort(Comparator.comparing(TableVo::getTableName));
        return tables;
    }

    private List<ColumnVo> queryColumns(DatabaseMetaData metaData, String catalog, String schemaPattern, String tableName) throws SQLException {
        Map<String, String> keyTypeMap = queryColumnKeyType(metaData, catalog, schemaPattern, tableName);
        List<ColumnVo> columns = new ArrayList<>();

        try (ResultSet rs = metaData.getColumns(catalog, schemaPattern, tableName, "%")) {
            while (rs.next()) {
                ColumnVo vo = new ColumnVo();
                vo.setTableName(tableName);
                vo.setColumnName(defaultString(rs.getString("COLUMN_NAME")));
                vo.setColumnComment(defaultString(rs.getString("REMARKS")));

                String typeName = defaultString(rs.getString("TYPE_NAME"));
                int size = rs.getInt("COLUMN_SIZE");
                int scale = rs.getInt("DECIMAL_DIGITS");
                vo.setDataType(typeName);
                vo.setDataLength(size > 0 ? String.valueOf(size) : "");
                vo.setNumericPrecision(size > 0 ? String.valueOf(size) : "");
                vo.setNumericScale(scale > 0 ? String.valueOf(scale) : "");
                vo.setColumnType(buildColumnType(typeName, size, scale));

                vo.setNullable(rs.getInt("NULLABLE") != DatabaseMetaData.columnNoNulls);
                vo.setColumnDefault(defaultString(rs.getString("COLUMN_DEF")));
                vo.setExtraInfo(defaultString(rs.getString("IS_GENERATEDCOLUMN")));

                String columnKey = keyTypeMap.getOrDefault(vo.getColumnName(), "");
                vo.setColumnKey(columnKey);
                vo.autoIncrement = "YES".equalsIgnoreCase(defaultString(rs.getString("IS_AUTOINCREMENT")));
                vo.primaryKey = "PRI".equals(columnKey);
                columns.add(vo);
            }
        }

        return columns;
    }

    private Map<String, String> queryColumnKeyType(DatabaseMetaData metaData, String catalog, String schemaPattern, String tableName) throws SQLException {
        Map<String, String> keyMap = new HashMap<>();

        try (ResultSet pkRs = metaData.getPrimaryKeys(catalog, schemaPattern, tableName)) {
            while (pkRs.next()) {
                String columnName = pkRs.getString("COLUMN_NAME");
                if (StringUtils.hasText(columnName)) {
                    keyMap.put(columnName, "PRI");
                }
            }
        }

        try (ResultSet indexRs = metaData.getIndexInfo(catalog, schemaPattern, tableName, false, false)) {
            while (indexRs.next()) {
                String columnName = indexRs.getString("COLUMN_NAME");
                if (!StringUtils.hasText(columnName) || "PRI".equals(keyMap.get(columnName))) {
                    continue;
                }
                boolean nonUnique = indexRs.getBoolean("NON_UNIQUE");
                if (!nonUnique) {
                    keyMap.put(columnName, "UNI");
                } else if (!"UNI".equals(keyMap.get(columnName))) {
                    keyMap.put(columnName, "MUL");
                }
            }
        }

        return keyMap;
    }

    private String buildColumnType(String typeName, int size, int scale) {
        if (!StringUtils.hasText(typeName)) {
            return "";
        }
        if (size <= 0) {
            return typeName;
        }
        if (scale > 0) {
            return typeName + "(" + size + "," + scale + ")";
        }
        return typeName + "(" + size + ")";
    }

    private String defaultString(String text) {
        return text == null ? "" : text;
    }

    private DataDictExportFileVo renderExportFile(ExportDataVo data, String exportType) {
        String baseName = (StringUtils.hasText(data.getDatabaseName()) ? data.getDatabaseName() : "database")
                + "_dict_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        DataDictExportFileVo file = new DataDictExportFileVo();
        switch (exportType) {
            case DataDictConstant.ExportFileType.HTML:
                file.setFileName(baseName + ".html");
                file.setContentType("text/html;charset=UTF-8");
                file.setContent(renderHtml(data).getBytes(StandardCharsets.UTF_8));
                return file;
            case DataDictConstant.ExportFileType.EXCEL:
                file.setFileName(baseName + ".xlsx");
                file.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                file.setContent(renderExcel(data));
                return file;
            case DataDictConstant.ExportFileType.WORD:
                file.setFileName(baseName + ".docx");
                file.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
                file.setContent(renderWord(data));
                return file;
            case DataDictConstant.ExportFileType.MARKDOWN:
            default:
                file.setFileName(baseName + ".md");
                file.setContentType("text/markdown;charset=UTF-8");
                file.setContent(renderMarkdown(data).getBytes(StandardCharsets.UTF_8));
                return file;
        }
    }

    private byte[] renderExcel(ExportDataVo data) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            // 创建标题样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);

            // 创建数据样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);

            // 创建汇总sheet
            Sheet summarySheet = workbook.createSheet("汇总");
            Row summaryRow = summarySheet.createRow(0);
            summaryRow.createCell(0).setCellValue("数据库名称");
            summaryRow.createCell(1).setCellValue(data.getDatabaseName());
            summaryRow = summarySheet.createRow(1);
            summaryRow.createCell(0).setCellValue("表数量");
            summaryRow.createCell(1).setCellValue(data.getTableList() == null ? 0 : data.getTableList().size());
            summarySheet.autoSizeColumn(0);
            summarySheet.autoSizeColumn(1);

            if (data.getTableList() != null) {
                for (TableVo table : data.getTableList()) {
                    String sheetName = table.getTableName();
                    // Excel sheet名称限制31字符，且不能包含特殊字符
                    if (sheetName.length() > 31) {
                        sheetName = sheetName.substring(0, 31);
                    }
                    sheetName = sheetName.replaceAll("[*\\/?\\[\\]]", "_");

                    Sheet sheet = workbook.createSheet(sheetName);

                    // 表头信息
                    Row infoRow = sheet.createRow(0);
                    infoRow.createCell(0).setCellValue("表名");
                    infoRow.createCell(1).setCellValue(table.getTableName());
                    infoRow = sheet.createRow(1);
                    infoRow.createCell(0).setCellValue("表注释");
                    infoRow.createCell(1).setCellValue(defaultString(table.getTableComment()));

                    // 空行
                    sheet.createRow(2);

                    // 字段表头
                    Row headerRow = sheet.createRow(3);
                    String[] headers = {"序号", "字段名", "字段类型", "是否为空", "默认值", "键类型", "字段注释"};
                    for (int i = 0; i < headers.length; i++) {
                        Cell cell = headerRow.createCell(i);
                        cell.setCellValue(headers[i]);
                        cell.setCellStyle(headerStyle);
                    }

                    // 字段数据
                    List<ColumnVo> columns = data.getTable2ColumnMap() == null ? null : data.getTable2ColumnMap().get(table.getTableName());
                    if (columns != null) {
                        int rowNum = 4;
                        int seq = 1;
                        for (ColumnVo column : columns) {
                            Row row = sheet.createRow(rowNum++);
                            row.createCell(0).setCellValue(seq++);
                            row.createCell(1).setCellValue(column.getColumnName());
                            row.createCell(2).setCellValue(column.getColumnType());
                            row.createCell(3).setCellValue(Boolean.TRUE.equals(column.getNullable()) ? "是" : "否");
                            row.createCell(4).setCellValue(defaultString(column.getColumnDefault()));
                            row.createCell(5).setCellValue(defaultString(column.getColumnKey()));
                            row.createCell(6).setCellValue(column.getColumnComment());

                            for (int i = 0; i < headers.length; i++) {
                                row.getCell(i).setCellStyle(dataStyle);
                            }
                        }
                    }

                    // 自动调整列宽
                    for (int i = 0; i < headers.length; i++) {
                        sheet.autoSizeColumn(i);
                        // 最小宽度
                        if (sheet.getColumnWidth(i) < 3000) {
                            sheet.setColumnWidth(i, 3000);
                        }
                    }
                }
            }

            workbook.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("生成Excel失败: " + e.getMessage(), e);
        }
    }

    private byte[] renderWord(ExportDataVo data) {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            // 标题
            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText("数据字典");
            titleRun.setBold(true);
            titleRun.setFontSize(18);

            // 数据库信息
            XWPFParagraph info = document.createParagraph();
            XWPFRun infoRun = info.createRun();
            infoRun.setText("数据库名称: " + data.getDatabaseName());
            infoRun.addBreak();
            infoRun.setText("表数量: " + (data.getTableList() == null ? 0 : data.getTableList().size()));

            if (data.getTableList() != null) {
                for (TableVo table : data.getTableList()) {
                    // 表名标题
                    XWPFParagraph tableTitle = document.createParagraph();
                    tableTitle.setSpacingBefore(200);
                    XWPFRun tableTitleRun = tableTitle.createRun();
                    tableTitleRun.setText(table.getTableName());
                    if (StringUtils.hasText(table.getTableComment())) {
                        tableTitleRun.setText(" (" + table.getTableComment() + ")");
                    }
                    tableTitleRun.setBold(true);
                    tableTitleRun.setFontSize(12);

                    // 创建表格
                    List<ColumnVo> columns = data.getTable2ColumnMap() == null ? null : data.getTable2ColumnMap().get(table.getTableName());
                    int rowCount = (columns == null ? 0 : columns.size()) + 1;
                    XWPFTable wordTable = document.createTable(rowCount, 7);

                    // 设置表头
                    String[] headers = {"序号", "字段名", "字段类型", "是否为空", "默认值", "键类型", "字段注释"};
                    XWPFTableRow headerRow = wordTable.getRow(0);
                    for (int i = 0; i < headers.length; i++) {
                        XWPFTableCell cell = headerRow.getCell(i);
                        cell.setText(headers[i]);
                        // 设置背景色
                        cell.setColor("D9D9D9");
                        // 设置加粗
                        for (XWPFParagraph p : cell.getParagraphs()) {
                            for (XWPFRun r : p.getRuns()) {
                                r.setBold(true);
                            }
                        }
                    }

                    // 填充数据
                    if (columns != null) {
                        int rowIdx = 1;
                        int seq = 1;
                        for (ColumnVo column : columns) {
                            XWPFTableRow row = wordTable.getRow(rowIdx++);
                            row.getCell(0).setText(String.valueOf(seq++));
                            row.getCell(1).setText(column.getColumnName());
                            row.getCell(2).setText(column.getColumnType());
                            row.getCell(3).setText(Boolean.TRUE.equals(column.getNullable()) ? "是" : "否");
                            row.getCell(4).setText(defaultString(column.getColumnDefault()));
                            row.getCell(5).setText(defaultString(column.getColumnKey()));
                            row.getCell(6).setText(column.getColumnComment());
                        }
                    }

                    // 设置表格边框
                    for (XWPFTableRow row : wordTable.getRows()) {
                        for (XWPFTableCell cell : row.getTableCells()) {
                            cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
                            for (XWPFParagraph p : cell.getParagraphs()) {
                                p.setAlignment(ParagraphAlignment.CENTER);
                            }
                        }
                    }
                }
            }

            document.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("生成Word失败: " + e.getMessage(), e);
        }
    }

    private String renderMarkdown(ExportDataVo data) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Data Dictionary\n\n");
        sb.append("- Database: ").append(data.getDatabaseName()).append("\n");
        sb.append("- Table Count: ").append(data.getTableList() == null ? 0 : data.getTableList().size()).append("\n\n");

        if (data.getTableList() == null) {
            return sb.toString();
        }

        for (TableVo table : data.getTableList()) {
            sb.append("## ").append(table.getTableName());
            if (StringUtils.hasText(table.getTableComment())) {
                sb.append(" - ").append(table.getTableComment());
            }
            sb.append("\n\n");
            sb.append("| Column | Type | Nullable | Default | Key | Comment |\n");
            sb.append("|---|---|---|---|---|---|\n");
            List<ColumnVo> columns = data.getTable2ColumnMap() == null ? null : data.getTable2ColumnMap().get(table.getTableName());
            if (columns != null) {
                for (ColumnVo column : columns) {
                    sb.append("| ")
                            .append(escapeMarkdown(column.getColumnName())).append(" | ")
                            .append(escapeMarkdown(column.getColumnType())).append(" | ")
                            .append(Boolean.TRUE.equals(column.getNullable()) ? "YES" : "NO").append(" | ")
                            .append(escapeMarkdown(column.getColumnDefault())).append(" | ")
                            .append(escapeMarkdown(column.getColumnKey())).append(" | ")
                            .append(escapeMarkdown(column.getColumnComment())).append(" |\n");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String escapeMarkdown(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", "\\|").replace("\n", "<br/>");
    }

    private String renderHtml(ExportDataVo data) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!doctype html><html><head><meta charset=\"UTF-8\">")
                .append("<style>")
                .append("body{font-family:Arial,sans-serif;font-size:13px;}")
                .append("table{border-collapse:collapse;width:100%;margin-bottom:24px;}")
                .append("th,td{border:1px solid #ddd;padding:6px;text-align:left;}")
                .append("th{background:#f5f5f5;}")
                .append("h2{margin-top:24px;}")
                .append("</style></head><body>");
        sb.append("<h1>Data Dictionary</h1>");
        sb.append("<p><strong>Database:</strong> ").append(escapeHtml(data.getDatabaseName())).append("</p>");

        if (data.getTableList() != null) {
            for (TableVo table : data.getTableList()) {
                sb.append("<h2>").append(escapeHtml(table.getTableName()));
                if (StringUtils.hasText(table.getTableComment())) {
                    sb.append(" - ").append(escapeHtml(table.getTableComment()));
                }
                sb.append("</h2>");
                sb.append("<table><thead><tr>")
                        .append("<th>Column</th><th>Type</th><th>Nullable</th><th>Default</th><th>Key</th><th>Comment</th>")
                        .append("</tr></thead><tbody>");
                List<ColumnVo> columns = data.getTable2ColumnMap() == null ? null : data.getTable2ColumnMap().get(table.getTableName());
                if (columns != null) {
                    for (ColumnVo column : columns) {
                        sb.append("<tr>")
                                .append("<td>").append(escapeHtml(column.getColumnName())).append("</td>")
                                .append("<td>").append(escapeHtml(column.getColumnType())).append("</td>")
                                .append("<td>").append(Boolean.TRUE.equals(column.getNullable()) ? "YES" : "NO").append("</td>")
                                .append("<td>").append(escapeHtml(column.getColumnDefault())).append("</td>")
                                .append("<td>").append(escapeHtml(column.getColumnKey())).append("</td>")
                                .append("<td>").append(escapeHtml(column.getColumnComment())).append("</td>")
                                .append("</tr>");
                    }
                }
                sb.append("</tbody></table>");
            }
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String generateHtmlPage() {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"zh-CN\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>数据字典导出工具</title>\n" +
                "    <style>\n" +
                "        * { box-sizing: border-box; margin: 0; padding: 0; }\n" +
                "        body {\n" +
                "            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;\n" +
                "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
                "            min-height: 100vh;\n" +
                "            padding: 40px 20px;\n" +
                "        }\n" +
                "        .container {\n" +
                "            max-width: 800px;\n" +
                "            margin: 0 auto;\n" +
                "            background: white;\n" +
                "            border-radius: 16px;\n" +
                "            box-shadow: 0 20px 60px rgba(0,0,0,0.3);\n" +
                "            overflow: hidden;\n" +
                "        }\n" +
                "        .header {\n" +
                "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
                "            color: white;\n" +
                "            padding: 30px;\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        .header h1 { font-size: 28px; margin-bottom: 8px; }\n" +
                "        .header p { opacity: 0.9; font-size: 14px; }\n" +
                "        .form { padding: 30px; }\n" +
                "        .form-group { margin-bottom: 20px; }\n" +
                "        .form-row { display: flex; gap: 20px; }\n" +
                "        .form-row .form-group { flex: 1; }\n" +
                "        label {\n" +
                "            display: block;\n" +
                "            margin-bottom: 8px;\n" +
                "            font-weight: 600;\n" +
                "            color: #333;\n" +
                "            font-size: 14px;\n" +
                "        }\n" +
                "        label .required { color: #e74c3c; margin-left: 4px; }\n" +
                "        input, select, textarea {\n" +
                "            width: 100%;\n" +
                "            padding: 12px 16px;\n" +
                "            border: 2px solid #e0e0e0;\n" +
                "            border-radius: 8px;\n" +
                "            font-size: 14px;\n" +
                "            transition: all 0.3s;\n" +
                "        }\n" +
                "        input:focus, select:focus, textarea:focus {\n" +
                "            outline: none;\n" +
                "            border-color: #667eea;\n" +
                "        }\n" +
                "        .hint {\n" +
                "            font-size: 12px;\n" +
                "            color: #888;\n" +
                "            margin-top: 4px;\n" +
                "        }\n" +
                "        .btn-group {\n" +
                "            display: flex;\n" +
                "            gap: 12px;\n" +
                "            margin-top: 30px;\n" +
                "        }\n" +
                "        .btn {\n" +
                "            flex: 1;\n" +
                "            padding: 14px 24px;\n" +
                "            border: none;\n" +
                "            border-radius: 8px;\n" +
                "            font-size: 16px;\n" +
                "            font-weight: 600;\n" +
                "            cursor: pointer;\n" +
                "            transition: all 0.3s;\n" +
                "        }\n" +
                "        .btn-primary {\n" +
                "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
                "            color: white;\n" +
                "        }\n" +
                "        .btn-primary:hover {\n" +
                "            transform: translateY(-2px);\n" +
                "            box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);\n" +
                "        }\n" +
                "        .btn-secondary {\n" +
                "            background: #f0f0f0;\n" +
                "            color: #333;\n" +
                "        }\n" +
                "        .btn-secondary:hover {\n" +
                "            background: #e0e0e0;\n" +
                "        }\n" +
                "        .btn:disabled {\n" +
                "            opacity: 0.6;\n" +
                "            cursor: not-allowed;\n" +
                "            transform: none !important;\n" +
                "        }\n" +
                "        .message {\n" +
                "            margin-top: 20px;\n" +
                "            padding: 12px 16px;\n" +
                "            border-radius: 8px;\n" +
                "            display: none;\n" +
                "            font-size: 14px;\n" +
                "        }\n" +
                "        .message.success {\n" +
                "            background: #d4edda;\n" +
                "            color: #155724;\n" +
                "            border: 1px solid #c3e6cb;\n" +
                "        }\n" +
                "        .message.error {\n" +
                "            background: #f8d7da;\n" +
                "            color: #721c24;\n" +
                "            border: 1px solid #f5c6cb;\n" +
                "        }\n" +
                "        .message.loading {\n" +
                "            background: #fff3cd;\n" +
                "            color: #856404;\n" +
                "            border: 1px solid #ffeaa7;\n" +
                "        }\n" +
                "        .db-badge {\n" +
                "            display: inline-block;\n" +
                "            padding: 4px 12px;\n" +
                "            background: #f0f0f0;\n" +
                "            border-radius: 20px;\n" +
                "            font-size: 12px;\n" +
                "            margin: 4px 4px 0 0;\n" +
                "            color: #666;\n" +
                "        }\n" +
                "        .supported-db { margin-top: 8px; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <div class=\"header\">\n" +
                "            <h1>数据字典导出工具</h1>\n" +
                "            <p>支持 MySQL、Oracle、PostgreSQL、SQL Server、ClickHouse、SQLite</p>\n" +
                "        </div>\n" +
                "        <form class=\"form\" id=\"dictForm\">\n" +
                "            <div class=\"form-group\">\n" +
                "                <label>数据库类型 <span class=\"required\">*</span></label>\n" +
                "                <select id=\"dbType\" name=\"dbType\" required>\n" +
                "                    <option value=\"\">请选择数据库类型</option>\n" +
                "                    <option value=\"mysql\">MySQL</option>\n" +
                "                    <option value=\"oracle\">Oracle</option>\n" +
                "                    <option value=\"postgresql\">PostgreSQL</option>\n" +
                "                    <option value=\"sqlserver\">SQL Server</option>\n" +
                "                    <option value=\"clickhouse\">ClickHouse</option>\n" +
                "                    <option value=\"sqlite\">SQLite</option>\n" +
                "                </select>\n" +
                "                <div class=\"supported-db\">\n" +
                "                    <span class=\"db-badge\">MySQL 5.7+</span>\n" +
                "                    <span class=\"db-badge\">Oracle 11g+</span>\n" +
                "                    <span class=\"db-badge\">PostgreSQL 9.5+</span>\n" +
                "                    <span class=\"db-badge\">SQL Server 2012+</span>\n" +
                "                    <span class=\"db-badge\">ClickHouse</span>\n" +
                "                    <span class=\"db-badge\">SQLite 3</span>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"form-row\">\n" +
                "                <div class=\"form-group\">\n" +
                "                    <label>主机地址 / 文件路径 <span class=\"required\">*</span></label>\n" +
                "                    <input type=\"text\" id=\"url\" name=\"url\" placeholder=\"127.0.0.1 或 /path/to/db.sqlite\" required>\n" +
                "                    <div class=\"hint\" id=\"urlHint\">数据库服务器IP地址或域名</div>\n" +
                "                </div>\n" +
                "                <div class=\"form-group\">\n" +
                "                    <label>端口</label>\n" +
                "                    <input type=\"text\" id=\"port\" name=\"port\" placeholder=\"3306\">\n" +
                "                    <div class=\"hint\" id=\"portHint\">默认端口会自动填充</div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"form-group\">\n" +
                "                <label>数据库名称</label>\n" +
                "                <input type=\"text\" id=\"databaseName\" name=\"databaseName\" placeholder=\"my_database\">\n" +
                "                <div class=\"hint\">要导出数据字典的数据库名称（SQLite可不填）</div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"form-row\">\n" +
                "                <div class=\"form-group\">\n" +
                "                    <label>用户名</label>\n" +
                "                    <input type=\"text\" id=\"userName\" name=\"userName\" placeholder=\"root\">\n" +
                "                </div>\n" +
                "                <div class=\"form-group\">\n" +
                "                    <label>密码</label>\n" +
                "                    <input type=\"password\" id=\"password\" name=\"password\" placeholder=\"\">\n" +
                "                </div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"form-group\">\n" +
                "                <label>指定导出表（可选）</label>\n" +
                "                <textarea id=\"includeTables\" name=\"includeTables\" rows=\"3\" placeholder=\"user, order, product&#10;留空则导出所有表\"></textarea>\n" +
                "                <div class=\"hint\">每行一个表名，或逗号分隔。留空则导出所有表</div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"form-group\">\n" +
                "                <label>导出格式 <span class=\"required\">*</span></label>\n" +
                "                <select id=\"exportFormatType\" name=\"exportFormatType\" required>\n" +
                "                    <option value=\"excel\">Excel (.xlsx)</option>\n" +
                "                    <option value=\"word\">Word (.docx)</option>\n" +
                "                    <option value=\"markdown\">Markdown (.md)</option>\n" +
                "                    <option value=\"html\">HTML (.html)</option>\n" +
                "                </select>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"btn-group\">\n" +
                "                <button type=\"button\" class=\"btn btn-secondary\" onclick=\"testConnection()\">\n" +
                "                    测试连接\n" +
                "                </button>\n" +
                "                <button type=\"submit\" class=\"btn btn-primary\">\n" +
                "                    导出数据字典\n" +
                "                </button>\n" +
                "            </div>\n" +
                "\n" +
                "            <div id=\"message\" class=\"message\"></div>\n" +
                "        </form>\n" +
                "    </div>\n" +
                "\n" +
                "    <script>\n" +
                "        const defaultPorts = {\n" +
                "            mysql: '3306',\n" +
                "            oracle: '1521',\n" +
                "            postgresql: '5432',\n" +
                "            sqlserver: '1433',\n" +
                "            clickhouse: '8123',\n" +
                "            sqlite: ''\n" +
                "        };\n" +
                "\n" +
                "        const dbTypeSelect = document.getElementById('dbType');\n" +
                "        const portInput = document.getElementById('port');\n" +
                "        const urlHint = document.getElementById('urlHint');\n" +
                "        const portHint = document.getElementById('portHint');\n" +
                "\n" +
                "        dbTypeSelect.addEventListener('change', function() {\n" +
                "            const dbType = this.value;\n" +
                "            if (defaultPorts[dbType]) {\n" +
                "                portInput.value = defaultPorts[dbType];\n" +
                "            } else {\n" +
                "                portInput.value = '';\n" +
                "            }\n" +
                "\n" +
                "            if (dbType === 'sqlite') {\n" +
                "                urlHint.textContent = 'SQLite数据库文件路径，如: /path/to/db.sqlite';\n" +
                "                portHint.textContent = 'SQLite不需要端口';\n" +
                "                document.getElementById('databaseName').placeholder = '可选，默认使用文件名';\n" +
                "            } else {\n" +
                "                urlHint.textContent = '数据库服务器IP地址或域名';\n" +
                "                portHint.textContent = '默认端口会自动填充';\n" +
                "                document.getElementById('databaseName').placeholder = 'my_database';\n" +
                "            }\n" +
                "        });\n" +
                "\n" +
                "        function showMessage(text, type) {\n" +
                "            const msg = document.getElementById('message');\n" +
                "            msg.textContent = text;\n" +
                "            msg.className = 'message ' + type;\n" +
                "            msg.style.display = 'block';\n" +
                "        }\n" +
                "\n" +
                "        function hideMessage() {\n" +
                "            document.getElementById('message').style.display = 'none';\n" +
                "        }\n" +
                "\n" +
                "        function setLoading(loading) {\n" +
                "            const buttons = document.querySelectorAll('.btn');\n" +
                "            buttons.forEach(btn => btn.disabled = loading);\n" +
                "        }\n" +
                "\n" +
                "        function getFormData() {\n" +
                "            const form = document.getElementById('dictForm');\n" +
                "            const formData = new FormData(form);\n" +
                "            const data = {};\n" +
                "            formData.forEach((value, key) => {\n" +
                "                data[key] = value;\n" +
                "            });\n" +
                "\n" +
                "            // 处理指定表\n" +
                "            if (data.includeTables) {\n" +
                "                data.includeTables = data.includeTables\n" +
                "                    .split(/[\\n,]+/)\n" +
                "                    .map(s => s.trim())\n" +
                "                    .filter(s => s);\n" +
                "            } else {\n" +
                "                data.includeTables = null;\n" +
                "            }\n" +
                "\n" +
                "            return data;\n" +
                "        }\n" +
                "\n" +
                "        async function testConnection() {\n" +
                "            hideMessage();\n" +
                "            setLoading(true);\n" +
                "            showMessage('正在测试连接...', 'loading');\n" +
                "\n" +
                "            try {\n" +
                "                const data = getFormData();\n" +
                "                const response = await fetch('/data/dict/test-connection', {\n" +
                "                    method: 'POST',\n" +
                "                    headers: { 'Content-Type': 'application/json' },\n" +
                "                    body: JSON.stringify(data)\n" +
                "                });\n" +
                "\n" +
                "                const result = await response.json();\n" +
                "                if (result.success) {\n" +
                "                    showMessage('连接成功！', 'success');\n" +
                "                } else {\n" +
                "                    showMessage('连接失败: ' + result.message, 'error');\n" +
                "                }\n" +
                "            } catch (err) {\n" +
                "                showMessage('请求失败: ' + err.message, 'error');\n" +
                "            } finally {\n" +
                "                setLoading(false);\n" +
                "            }\n" +
                "        }\n" +
                "\n" +
                "        document.getElementById('dictForm').addEventListener('submit', async function(e) {\n" +
                "            e.preventDefault();\n" +
                "            hideMessage();\n" +
                "            setLoading(true);\n" +
                "            showMessage('正在导出数据字典，请稍候...', 'loading');\n" +
                "\n" +
                "            try {\n" +
                "                const data = getFormData();\n" +
                "                const response = await fetch('/data/dict/export', {\n" +
                "                    method: 'POST',\n" +
                "                    headers: { 'Content-Type': 'application/json' },\n" +
                "                    body: JSON.stringify(data)\n" +
                "                });\n" +
                "\n" +
                "                if (!response.ok) {\n" +
                "                    const error = await response.json();\n" +
                "                    throw new Error(error.message || '导出失败');\n" +
                "                }\n" +
                "\n" +
                "                // 获取文件名\n" +
                "                const disposition = response.headers.get('content-disposition');\n" +
                "                let filename = 'data_dict';\n" +
                "                if (disposition) {\n" +
                "                    const match = disposition.match(/filename=\"?([^\"]+)\"?/);\n" +
                "                    if (match) filename = match[1];\n" +
                "                }\n" +
                "\n" +
                "                // 下载文件\n" +
                "                const blob = await response.blob();\n" +
                "                const url = window.URL.createObjectURL(blob);\n" +
                "                const a = document.createElement('a');\n" +
                "                a.href = url;\n" +
                "                a.download = filename;\n" +
                "                document.body.appendChild(a);\n" +
                "                a.click();\n" +
                "                window.URL.revokeObjectURL(url);\n" +
                "                document.body.removeChild(a);\n" +
                "\n" +
                "                showMessage('导出成功！文件已下载', 'success');\n" +
                "            } catch (err) {\n" +
                "                showMessage('导出失败: ' + err.message, 'error');\n" +
                "            } finally {\n" +
                "                setLoading(false);\n" +
                "            }\n" +
                "        });\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
    }
}
