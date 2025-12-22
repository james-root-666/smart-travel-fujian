package com.example.smarttrave.annotation;

import org.springframework.stereotype.Service;
import java.lang.annotation.*;

/**
 * 智能助手服务注解，用于配置 AI 模型的流式输出
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Service
public @interface AiService {
    /**
     * AI 模型名称
     */
    String model() default "qwen-max";

    /**
     * 是否启用流式输出
     */
    boolean streaming() default true;
}
