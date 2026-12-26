package com.opencart.utils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import com.opencart.exceptions.TestDataException;

/**
 * Reads Excel (.xlsx / .xls) test data sheets from classpath testdata/ using Apache POI.
 * Converts each data row into a Map keyed by header column name, or into Object[][] for TestNG.
 */
public class ExcelReader {

    private ExcelReader() {
    }

    /**
     * Reads all non-empty rows of a sheet as a list of Maps (header -> cell string).
     */
    public static List<Map<String, String>> readSheetAsMaps(String fileName, String sheetName) {
        if (fileName == null || fileName.isBlank() || sheetName == null || sheetName.isBlank()) {
            throw new TestDataException("Excel file name and sheet name must not be blank");
        }

        try (InputStream input = ExcelReader.class.getClassLoader()
                .getResourceAsStream("testdata/" + fileName)) {

            if (input == null) {
                throw new TestDataException("Excel test data file not found: testdata/" + fileName);
            }

            try (Workbook workbook = WorkbookFactory.create(input)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new TestDataException(
                            "Sheet '" + sheetName + "' not found in " + fileName);
                }

                Row headerRow = sheet.getRow(0);
                if (headerRow == null) {
                    throw new TestDataException(
                            "Header row is missing in sheet '" + sheetName + "' of " + fileName);
                }

                DataFormatter formatter = new DataFormatter();
                int colCount = headerRow.getLastCellNum();
                List<String> headers = new ArrayList<>(colCount);
                for (int c = 0; c < colCount; c++) {
                    Cell cell = headerRow.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    headers.add(formatter.formatCellValue(cell).trim());
                }

                List<Map<String, String>> rows = new ArrayList<>();
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row dataRow = sheet.getRow(r);
                    if (dataRow == null || isRowBlank(dataRow, colCount, formatter)) {
                        continue;
                    }
                    Map<String, String> rowMap = new LinkedHashMap<>();
                    for (int c = 0; c < colCount; c++) {
                        String header = headers.get(c);
                        if (!header.isEmpty()) {
                            Cell cell = dataRow.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                            rowMap.put(header, formatter.formatCellValue(cell).trim());
                        }
                    }
                    rows.add(rowMap);
                }
                return rows;
            }
        } catch (TestDataException e) {
            throw e;
        } catch (Exception e) {
            throw new TestDataException(
                    "Failed to read Excel sheet '" + sheetName + "' from " + fileName, e);
        }
    }

    /**
     * Converts a sheet into TestNG DataProvider Object[][] where each invocation receives a Map<String, String>.
     */
    public static Object[][] readSheetForDataProvider(String fileName, String sheetName) {
        List<Map<String, String>> rows = readSheetAsMaps(fileName, sheetName);
        if (rows.isEmpty()) {
            throw new TestDataException(
                    "No data rows found in sheet '" + sheetName + "' of " + fileName);
        }
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            data[i][0] = rows.get(i);
        }
        return data;
    }

    private static boolean isRowBlank(Row row, int colCount, DataFormatter formatter) {
        for (int c = 0; c < colCount; c++) {
            Cell cell = row.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            if (!formatter.formatCellValue(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
