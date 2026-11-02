package com.anttu.data.dict.i18n;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @ClassName：LocalUtils
 * @Description：获取 i18n 键值
 * @author：Anttu
 * @Date：16/1/2023 17:15
 */
@Component
public class LocalUtils {
    private static MessageSource messageSource;

    public LocalUtils(MessageSource messageSource)
    {
        LocalUtils.messageSource = messageSource;
    }

    /**
     * 获取单个国际化翻译值
     */
    public static String get(String msgKey)
    {
        try
        {
            return messageSource.getMessage(msgKey, null, LocaleContextHolder.getLocale());
        }
        catch (Exception e)
        {
            return msgKey;
        }
    }
}