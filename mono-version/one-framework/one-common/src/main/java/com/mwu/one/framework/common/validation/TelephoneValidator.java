package com.mwu.one.framework.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

public class TelephoneValidator implements ConstraintValidator<Telephone, String> {


    // 国际手机号（E.164 格式），例如 +8613712345678 或 8613712345678 或 13712345678
    // 用于校验国际手机号是否符合 E.164 标准格式。E.164 是一种国际电话号码格式规范，要求电话号码以国家代码开头，后跟最多 15 位数字
   // ^ 表示匹配字符串的开头。
    //[+]? 表示可选的加号（+），用于表示国际号码前缀。
    //[1-9] 要求国家代码以 1 到 9 的数字开头，避免无效的国家代码（如 0）。 已支持以 + 或 00 作为国际前缀
    private static final Pattern PATTERN_MOBILE = Pattern.compile("^[+]?[1-9]\\d{1,14}$");
    // 座机/固话（含区号和可选国际/区号分隔符）
    /*
    (?:\\+\\d{1,3}[- ]?)? 是一个非捕获组，表示可选的国际前缀部分：
            \\+ 匹配加号（+），表示国际号码前缀。
            \\d{1,3} 匹配 1 到 3 位的国家代码。
            [- ]? 表示国家代码后可选的分隔符（- 或空格）。
            (?:0\\d{2,3}[- ]?)? 是另一个非捕获组，表示可选的区号部分：
            0 表示区号以 0 开头。
            \\d{2,3} 匹配 2 到 3 位的区号数字。
            [- ]? 表示区号后可选的分隔符。
            \\d{7,8} 匹配 7 到 8 位的固话号码。
    $ 表示匹配字符串的结尾。
    整体上，这个正则表达式允许以下格式的座机号码：
            +86-010-12345678（带国际前缀和分隔符）
            010-12345678（带区号和分隔符）
            12345678（无区号的固话号码）

     */
    private static final Pattern PATTERN_TEL = Pattern.compile(
            "^(?:\\+\\d{1,3}[- ]?)?(?:0\\d{2,3}[- ]?)?\\d{7,8}$"
    );
    @Override
    public void initialize(Telephone annotation) {
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {


        // 如果为空，默认不校验（视为通过）
        if (!StringUtils.hasText(value)) {
            return true;
        }
        // 检查是否为座机或手机号
        return PATTERN_TEL.matcher(value).matches() || PATTERN_MOBILE.matcher(value).matches();
    }

}
