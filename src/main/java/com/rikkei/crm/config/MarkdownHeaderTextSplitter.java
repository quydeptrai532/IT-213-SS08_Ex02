package com.rikkei.crm.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Header-based Markdown splitter.
 *
 * Spring AI hiện tại tập trung TextSplitter API vào TokenTextSplitter;
 * vì vậy class này triển khai TextSplitter để chia Markdown theo heading
 * mà không phụ thuộc vào một MarkdownHeaderTextSplitter không có trong
 * API current.
 *
 * Header được giữ ở đầu mỗi chunk để bảo toàn ngữ cảnh.
 */
public class MarkdownHeaderTextSplitter extends TextSplitter {

    private final List<String> headers;
    private final int minChunkSizeChars;

    private static final Pattern HEADER_PATTERN =
            Pattern.compile("^(#{1,6})\\s+(.+?)\\s*$", Pattern.MULTILINE);

    public MarkdownHeaderTextSplitter(List<String> headers, int minChunkSizeChars) {
        this.headers = List.copyOf(headers);
        this.minChunkSizeChars = minChunkSizeChars;
    }

    @Override
    protected List<String> splitText(String text) {
        List<String> chunks = new ArrayList<>();

        Matcher matcher = HEADER_PATTERN.matcher(text);
        String currentHeader = "";
        int currentStart = 0;

        while (matcher.find()) {
            String marker = matcher.group(1);
            if (!headers.contains(marker)) {
                continue;
            }

            if (matcher.start() > currentStart) {
                String content = text.substring(currentStart, matcher.start()).trim();
                addChunk(chunks, currentHeader, content);
            }

            currentHeader = matcher.group(0).trim();
            currentStart = matcher.start();
        }

        if (currentStart < text.length()) {
            String content = text.substring(currentStart).trim();
            addChunk(chunks, currentHeader, content);
        }

        if (chunks.isEmpty() && text != null && !text.isBlank()) {
            chunks.add(text.trim());
        }

        return chunks;
    }

    private void addChunk(List<String> chunks, String header, String content) {
        if (content == null || content.isBlank()) {
            return;
        }

        String chunk = header.isBlank()
                ? content
                : header + "\n\n" + content;

        if (chunk.length() >= minChunkSizeChars) {
            chunks.add(chunk);
        }
    }

    @Override
    public List<Document> apply(List<Document> documents) {
        List<Document> result = new ArrayList<>();

        for (Document document : documents) {
            List<String> chunks = splitText(document.getText());

            for (String chunk : chunks) {
                result.add(new Document(chunk, Map.copyOf(document.getMetadata())));
            }
        }

        return result;
    }
}
