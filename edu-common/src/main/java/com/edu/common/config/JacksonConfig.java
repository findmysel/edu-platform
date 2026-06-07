package com.edu.common.config;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson 全局配置
 * 解决 Long 类型 ID 传到前端 JavaScript 精度丢失的问题
 * （JS 最大安全整数为 2^53-1，雪花算法生成的 ID 超出此范围）
 * 注意：使用 modulesToInstall 追加模块，不能用 modules 否则会替换掉
 * Spring Boot 默认的 JavaTimeModule（导致 LocalDateTime 序列化失败）
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule();
            // Long 和 long 类型序列化为字符串，避免 JS 精度丢失
            module.addSerializer(Long.class, ToStringSerializer.instance);
            module.addSerializer(Long.TYPE, ToStringSerializer.instance);
            // 使用 modulesToInstall 追加，不替换已有模块（保留 JavaTimeModule）
            builder.modulesToInstall(module);
        };
    }
}
