package com.poiji.deserialize;

import com.poiji.annotation.ExcelCell;
import com.poiji.bind.Poiji;
import com.poiji.option.PoijiOptions;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class DisableXLSXNumberCellFormatStylesTest {

    private static final String[] FORMATS = {"General", "0.00", "#,##0", "0%", "0.0", "(0.00)", "0.00E+00"};

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    public static class Item {
        @ExcelCell(0)
        String amount;

        @ExcelCell(1)
        String date;
    }

    @Test
    public void shouldDisableNumberFormatOfEveryStyle() throws IOException {
        List<Item> items = Poiji.fromExcel(workbook(), Item.class,
                PoijiOptions.PoijiOptionsBuilder.settings().disableXLSXNumberCellFormat().build());

        assertThat(items.size(), is(FORMATS.length));
        for (int i = 0; i < FORMATS.length; i++) {
            assertThat(FORMATS[i], items.get(i).amount, is("1234.567"));
        }
    }

    @Test
    public void shouldKeepDateFormat() throws IOException {
        List<Item> items = Poiji.fromExcel(workbook(), Item.class,
                PoijiOptions.PoijiOptionsBuilder.settings().disableXLSXNumberCellFormat().build());

        for (Item item : items) {
            assertThat(item.date, is("2024-03-15"));
        }
    }

    private File workbook() throws IOException {
        File file = folder.newFile("styles.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(file)) {
            Sheet sheet = workbook.createSheet();
            sheet.createRow(0).createCell(0).setCellValue("amount");
            CellStyle[] styles = new CellStyle[FORMATS.length];
            for (int i = 0; i < FORMATS.length; i++) {
                // The first one is the default style of the workbook, index 0.
                styles[i] = i == 0 ? workbook.getCellStyleAt(0) : workbook.createCellStyle();
                styles[i].setDataFormat(workbook.createDataFormat().getFormat(FORMATS[i]));
            }
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("yyyy-mm-dd"));
            for (int i = 0; i < FORMATS.length; i++) {
                Row row = sheet.createRow(i + 1);
                Cell amount = row.createCell(0);
                amount.setCellValue(1234.567);
                amount.setCellStyle(styles[i]);
                Cell date = row.createCell(1);
                date.setCellValue(LocalDate.of(2024, 3, 15));
                date.setCellStyle(dateStyle);
            }
            workbook.write(out);
        }
        return file;
    }
}
