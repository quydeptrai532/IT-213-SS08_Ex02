package com.rikkei.crm.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.ai.transformer.splitter.TextSplitter;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class CrmChunkingConfigTest {

    @Test
    void shouldRegisterBothTextSplitterBeans() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(CrmChunkingConfig.class)) {

            TextSplitter tokenSplitter =
                    context.getBean("crmTokenTextSplitter", TextSplitter.class);
            TextSplitter headerSplitter =
                    context.getBean("crmHeaderTextSplitter", TextSplitter.class);

            assertNotNull(tokenSplitter);
            assertNotNull(headerSplitter);
        }
    }
}
