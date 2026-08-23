package com.rikkei.crm.config;

import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Cấu hình hai chiến lược chunking cho tài liệu CRM.
 *
 * Token-based:
 *  - Phù hợp tài liệu quy trình có các bước tương đối ngắn.
 *  - Giữ separator và dùng minChunkSizeChars để tránh chunk quá vụn.
 *
 * Header-based:
 *  - Phù hợp quy chế/chính sách Markdown có cấu trúc #, ##, ###.
 *  - Mỗi chunk bắt đầu bằng header tương ứng để giữ ngữ cảnh.
 */
@Configuration
public class CrmChunkingConfig {

    /**
     * Token-based splitter cho Loại A: Quy trình hoàn tiền.
     *
     * chunkSize = 600 tokens:
     *   đủ lớn để một nhóm bước liên quan có thể nằm cùng chunk.
     *
     * minChunkSizeChars = 200:
     *   tránh tạo chunk quá ngắn, giúp embedding có đủ ngữ cảnh.
     *
     * minChunkLengthToEmbed = 20:
     *   loại các đoạn cực ngắn, không có giá trị semantic.
     *
     * keepSeparator = true:
     *   giữ newline và dấu câu làm ranh giới ngữ nghĩa.
     */
    @Bean("crmTokenTextSplitter")
    public TextSplitter crmTokenTextSplitter() {
        return TokenTextSplitter.builder()
                .withChunkSize(600)
                .withMinChunkSizeChars(200)
                .withMinChunkLengthToEmbed(20)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .withPunctuationMarks(List.of('.', '?', '!', '\n', ';', ':'))
                .build();
    }

    /**
     * Header-based splitter cho Loại B: Quy chế khách hàng thân thiết.
     *
     * Ví dụ:
     * # Chương I
     * ## Điều 1
     * ### Khoản 1
     *
     * Header được giữ lại trong chunk để khi retrieval trả về một đoạn,
     * LLM vẫn biết đoạn đó thuộc Chương/Điều nào.
     */
    @Bean("crmHeaderTextSplitter")
    public TextSplitter crmHeaderTextSplitter() {
        return new MarkdownHeaderTextSplitter(
                List.of("#", "##", "###"),
                120
        );
    }
}
