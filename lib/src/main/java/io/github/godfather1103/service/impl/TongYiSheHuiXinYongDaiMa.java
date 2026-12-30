package io.github.godfather1103.service.impl;

import io.github.godfather1103.constant.Constant;
import io.github.godfather1103.service.BaseCheckAndParse;
import io.github.godfather1103.utils.CheckAndParseFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * <p>Title:        Godfather1103's Github</p>
 * <p>Copyright:    Copyright (c) 2026</p>
 * <p>Company:      <a href="https://github.com/godfather1103">https://github.com/godfather1103</a></p>
 * 类描述：统一社会信用代码校验跟提取工具(GB 32100-2015)
 * <p>
 * 代码由18位组成，第1位为登记管理部门代码，第2位为机构类别代码，第3~8位为登记管理机关
 * 行政区划码(6位数字)，第9~17位为主体标识码(组织机构代码)，第18位为校验码，代码字符集不含
 * I、O、S、V、Z。第1~2位按标准表2、表3校验登记管理部门代码跟机构类别代码的合法组合(范围
 * 随标准修订扩展，如2016年第1号修改单新增了A、N)；第3~8位按行政区划代码(GB/T 2260)校验
 * 省级头两位形状，不校验区划真实存在性，登记管理机关为国家局本级时行政区划码为100000，
 * 单独放行；第18位按标准计算校验码。标准中代码均为大写，本校验忽略大小写，小写形态同样
 * 通过校验。
 *
 * @author 作者: Jack Chu E-mail: chuchuanbao@gmail.com
 * @version 1.0
 * @date 创建时间：2026/12/30 16:14
 * @since 1.0
 */
public class TongYiSheHuiXinYongDaiMa extends BaseCheckAndParse {

    /**
     * 代码字符集(不含I、O、S、V、Z)，字符在串中的下标即其对应的数值
     */
    private static final String CHAR_SET = "0123456789ABCDEFGHJKLMNPQRTUWXY";

    /**
     * 代码字符集对应的正则表达式(只写大写，配合regex()中的(?i)即可忽略大小写)
     */
    private static final String CHAR_SET_REGEX = "[0-9A-HJ-NPQRTUWXY]";

    /**
     * 登记管理部门代码跟机构类别代码的合法组合(GB 32100-2015表2、表3)
     */
    private static final String DEPT_ORG_REGEX =
            "(?:1[1239]|2[19]|3[1-59]|4[19]|5[1239]|6[129]|7[129]|8[19]|9[123]|A[19]|N[1239]|Y1)";

    private static final List<Integer> CHECK_SUM_WEIGHT = Arrays.asList(
            1, 3, 9, 27, 19, 26, 16, 17, 20, 29, 25, 13, 8, 24, 10, 30, 28
    );

    @Override
    public String regex() {
        // (?i)忽略大小写；第1~2位为登记管理部门代码跟机构类别代码(表2、表3)；前后不能紧邻
        // 数字或字母，避免从更长的编号中截取出代码
        return "(?i)(?<![0-9A-Za-z])" + DEPT_ORG_REGEX + "\\d{6}" + CHAR_SET_REGEX + "{10}(?![0-9A-Za-z])";
    }

    @Override
    public String desensitizationFormat() {
        return "$1**********$2";
    }

    @Override
    public String desensitizationRegex() {
        return "(.{4}).{10}(.{4})";
    }

    /**
     * 计算校验码<BR>
     * 校验码C18=31-MOD(前17位加权和,31)，加权和除以31余0时校验码用0表示。
     * 忽略大小写，统一转成大写后再计算
     *
     * @param content 参数
     * @return 结果
     * @author 作者: Jack Chu E-mail: chuchuanbao@gmail.com
     * @date 创建时间：2026/12/30 16:14
     */
    private Boolean checksum(String content) {
        if (Objects.isNull(content) || content.isEmpty()) {
            return false;
        }
        // 忽略大小写，统一转成大写后再计算
        content = content.toUpperCase(Locale.ROOT);
        int sum = 0;
        for (int i = 0; i < content.length() - 1; i++) {
            sum += CHECK_SUM_WEIGHT.get(i) * CHAR_SET.indexOf(content.charAt(i));
        }
        return CHAR_SET.charAt((31 - sum % 31) % 31) == content.charAt(17);
    }

    @Override
    protected Boolean doGuoBiaoCheck(String content) {
        String xzqh = content.substring(2, 8);
        // 登记管理机关为国家局本级时行政区划码为100000，不在GB/T 2260的省级头两位范围内
        if (!"100000".equals(xzqh)
                && !CheckAndParseFactory.findOpt(Constant.CHECK_XZQH)
                .orElseThrow(() -> new IllegalArgumentException("未找到校验器"))
                .check(xzqh)) {
            // 行政区划码不符合标准
            return false;
        }
        // 计算校验和
        return checksum(content);
    }

    @Override
    public String desc() {
        return "统一社会信用代码(GB 32100-2015)";
    }

    @Override
    public String key() {
        return Constant.CHECK_TYSHXYDM;
    }
}
