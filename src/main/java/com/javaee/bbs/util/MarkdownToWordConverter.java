package com.javaee.bbs.util;

import org.apache.poi.xwpf.usermodel.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownToWordConverter {

    private static final Pattern HEADER_PATTERN = Pattern.compile("^(#{1,6})\\s+(.+)");
    private static final Pattern BOLD_PATTERN = Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final Pattern INLINE_CODE_PATTERN = Pattern.compile("`(.+?)`");
    private static final Pattern LINK_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
    private static final Pattern LIST_ITEM_PATTERN = Pattern.compile("^(\\s*)([-*+])\\s+(.+)");
    private static final Pattern TABLE_PATTERN = Pattern.compile("\\|(.+)\\|");

    public static void convert(String markdownPath, String outputPath) throws IOException {
        String markdown = readFile(markdownPath);
        XWPFDocument document = new XWPFDocument();
        parseMarkdown(markdown, document);
        
        try (FileOutputStream out = new FileOutputStream(outputPath)) {
            document.write(out);
        }
        document.close();
        System.out.println("Word文档生成成功: " + outputPath);
    }

    private static String readFile(String path) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private static void parseMarkdown(String markdown, XWPFDocument document) {
        String[] lines = markdown.split("\n");
        boolean inCodeBlock = false;
        boolean inTable = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];

            if (line.startsWith("```")) {
                inCodeBlock = !inCodeBlock;
                continue;
            }

            if (inCodeBlock) {
                XWPFParagraph codePara = document.createParagraph();
                XWPFRun codeRun = codePara.createRun();
                codeRun.setFontFamily("Courier New");
                codeRun.setFontSize(10);
                codeRun.setColor("0070C0");
                codeRun.setText(line);
                continue;
            }

            Matcher headerMatcher = HEADER_PATTERN.matcher(line);
            if (headerMatcher.find()) {
                int level = headerMatcher.group(1).length();
                String title = headerMatcher.group(2);
                
                XWPFParagraph heading = document.createParagraph();
                heading.setSpacingBefore(300);
                heading.setSpacingAfter(100);
                
                XWPFRun run = heading.createRun();
                run.setBold(true);
                run.setText(title);
                
                switch (level) {
                    case 1:
                        run.setFontSize(20);
                        break;
                    case 2:
                        run.setFontSize(16);
                        break;
                    case 3:
                        run.setFontSize(14);
                        break;
                    default:
                        run.setFontSize(12);
                }
                continue;
            }

            Matcher listMatcher = LIST_ITEM_PATTERN.matcher(line);
            if (listMatcher.find()) {
                XWPFParagraph listPara = document.createParagraph();
                int indent = listMatcher.group(1).length();
                listPara.setIndentationLeft(indent * 100 + 200);
                
                XWPFRun run = listPara.createRun();
                run.setText("• " + processInlineMarkdown(listMatcher.group(3)));
                continue;
            }

            Matcher tableMatcher = TABLE_PATTERN.matcher(line);
            if (tableMatcher.find() && line.contains("|---")) {
                inTable = true;
                if (i > 0) {
                    String headerLine = lines[i - 1];
                    String[] headers = headerLine.split("\\|");
                    XWPFTable table = document.createTable(1, headers.length - 2);
                    
                    for (int j = 1; j < headers.length - 1; j++) {
                        table.getRow(0).getCell(j - 1).setText(headers[j].trim());
                    }
                }
                continue;
            }

            if (inTable && tableMatcher.find()) {
                String[] cells = line.split("\\|");
                if (cells.length > 2) {
                    XWPFTable table = document.getTableArray(document.getTables().size() - 1);
                    XWPFTableRow row = table.createRow();
                    for (int j = 1; j < Math.min(cells.length - 1, table.getRow(0).getTableCells().size() + 1); j++) {
                        row.getCell(j - 1).setText(cells[j].trim());
                    }
                }
                continue;
            }

            if (inTable && !tableMatcher.find()) {
                inTable = false;
            }

            if (line.trim().isEmpty()) {
                continue;
            }

            XWPFParagraph paragraph = document.createParagraph();
            paragraph.setIndentationFirstLine(400);
            paragraph.setSpacingBefore(20);
            paragraph.setSpacingAfter(20);
            
            XWPFRun run = paragraph.createRun();
            run.setFontSize(11);
            run.setText(processInlineMarkdown(line));
        }
    }

    private static String processInlineMarkdown(String text) {
        text = LINK_PATTERN.matcher(text).replaceAll("$1");
        text = BOLD_PATTERN.matcher(text).replaceAll("$1");
        text = INLINE_CODE_PATTERN.matcher(text).replaceAll("$1");
        return text;
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("用法: java MarkdownToWordConverter <input.md> <output.docx>");
            return;
        }
        
        try {
            convert(args[0], args[1]);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
