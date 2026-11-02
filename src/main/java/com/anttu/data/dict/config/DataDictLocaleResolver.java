package com.anttu.data.dict.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

/**
 * 三种语言获取方式
 * 方法一：请求头 header 中获取
 * 方法二：请求参数获取
 * 方法三：cookies 中获取
 *
 * @ClassName：DataDictLocaleResolver
 * @Description：自定义语言解析器
 * @author：Anttu
 * @Date：24/11/2022 21:06
 */
public class DataDictLocaleResolver implements LocaleResolver {

    @Value("${i18n.lang.header:Accept-Language}")
    private String langHeader;

    @Value("${i18n.lang.cookie:lang}")
    private String langCookie;

    @Value("${i18n.lang.parameter:lang}")
    private String langParameter;

    @Value("${i18n.split:_}")
    private String langSplit;

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        Locale locale = Locale.getDefault();

        String paramLang = request.getParameter(langParameter);
        Locale fromParam = parseLocale(paramLang);
        if (fromParam != null) {
            return fromParam;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (langCookie.equals(cookie.getName())) {
                    Locale fromCookie = parseLocale(cookie.getValue());
                    if (fromCookie != null) {
                        return fromCookie;
                    }
                }
            }
        }

        String header = request.getHeader(langHeader);
        Locale fromHeader = parseLocale(header);
        if (fromHeader != null) {
            return fromHeader;
        }

        return locale;
    }

    private Locale parseLocale(String source) {
        if (!StringUtils.hasText(source)) {
            return null;
        }

        String normalized = source.trim();
        int commaIndex = normalized.indexOf(",");
        if (commaIndex > -1) {
            normalized = normalized.substring(0, commaIndex);
        }
        normalized = normalized.replace("-", langSplit);

        String[] split = normalized.split(langSplit);
        if (split.length > 1) {
            return new Locale(split[0], split[1]);
        }
        return new Locale(split[0]);
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        // no-op
    }
}
