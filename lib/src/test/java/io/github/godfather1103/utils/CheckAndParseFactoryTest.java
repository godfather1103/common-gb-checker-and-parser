package io.github.godfather1103.utils;

import io.github.godfather1103.constant.Constant;
import io.github.godfather1103.service.BaseCheckAndParse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckAndParseFactoryTest {

    @Test
    void testZjhm() {
        BaseCheckAndParse checkAndParse = CheckAndParseFactory.find(Constant.CHECK_ZJHM);
        // 妈祖身份证
        assertTrue(
                checkAndParse.check("350321096003237001"),
                "妈祖身份证校验出错了"
        );
        System.out.println("350321096003237001:" + checkAndParse.desensitizationData("350321096003237001"));
        Assertions.assertThrows(RuntimeException.class, () -> System.out.println("null:" + checkAndParse.desensitizationData(null)));
        System.out.println("null:" + checkAndParse.desensitizationData(null, true));
        assertTrue(
                checkAndParse.check("440524188001010014"),
                "身份校验出错"
        );
        assertTrue(
                checkAndParse.check("11010519491231002X"),
                "身份校验出错"
        );
        assertTrue(
                checkAndParse.check("11010519491231002x"),
                "身份校验出错"
        );
        assertFalse(
                checkAndParse.check("110105194912310022"),
                "这个应该是错误的证件号码"
        );
        System.out.println(checkAndParse.parse("说来很多人怕是不知道！妈祖不仅能够乘飞机、坐动车，人家还有身份证！\n" +
                "据南方都市报报道，妈祖的身份证号是350321096003237001，姓名为林默。\n"));
    }

    @Test
    void testHaoPai() {
        BaseCheckAndParse checkAndParse = CheckAndParseFactory.find(Constant.CHECK_JDCHP);
        assertTrue(
                checkAndParse.check("川A10TF1"),
                "机动车川A10TF1"
        );
        System.out.println("川A10TF1:" + checkAndParse.desensitizationData("川A10TF1"));
        assertTrue(
                checkAndParse.check("川A10TF11"),
                "机动车川A10TF11"
        );
        assertTrue(
                checkAndParse.check("川A10TF学"),
                "机动车川A10TF学"
        );
        assertTrue(
                checkAndParse.check("川A10TF警"),
                "机动车川A10TF警"
        );
        assertFalse(
                checkAndParse.check("川A10TF警1"),
                "这个应该是错误的车牌"
        );
        System.out.println(checkAndParse.parse("川A10TF1\n川A10TF11\n川A10TF学\n川A10TF警\n"));
    }

    @Test
    void testSjh() {
        BaseCheckAndParse checkAndParse = CheckAndParseFactory.find(Constant.CHECK_ZGDLSHJ);
        assertTrue(
                checkAndParse.check("13451341234"),
                "13451341234"
        );
        System.out.println("13451341234:" + checkAndParse.desensitizationData("13451341234"));
        assertTrue(
                checkAndParse.check("8613451341234"),
                "8613451341234"
        );
        System.out.println("8613451341234:" + checkAndParse.desensitizationData("8613451341234"));
        assertTrue(
                checkAndParse.check("008613451341234"),
                "008613451341234"
        );
        System.out.println("008613451341234:" + checkAndParse.desensitizationData("008613451341234"));
        assertTrue(
                checkAndParse.check("+8613451341234"),
                "+8613451341234"
        );
        System.out.println("+8613451341234:" + checkAndParse.desensitizationData("+8613451341234"));
        assertFalse(
                checkAndParse.check("12451341234"),
                "这个应该是错误的"
        );
        Assertions.assertThrows(RuntimeException.class, () -> checkAndParse.desensitizationData("12451341234"));
        System.out.println("12451341234:" + checkAndParse.desensitizationData("12451341234", true));
        System.out.println(checkAndParse.parse("13451341234\n8613451341234\n008613451341234\n+8613451341234\n1+8613451341234\n"));
    }

    @Test
    void testXzqh() {
        BaseCheckAndParse checkAndParse = CheckAndParseFactory.find(Constant.CHECK_XZQH);
        System.out.println(checkAndParse.desensitizationData("510802"));
    }

    @Test
    void testTyshxydm() {
        BaseCheckAndParse checkAndParse = CheckAndParseFactory.find(Constant.CHECK_TYSHXYDM);
        // 标准GB 32100-2015附录B中的计算实例
        assertTrue(
                checkAndParse.check("91350100M000100Y43"),
                "标准附录中的计算实例校验出错"
        );
        assertTrue(
                checkAndParse.check("91110000802100433B"),
                "校验码为字母的代码校验出错"
        );
        System.out.println("91110000802100433B:" + checkAndParse.desensitizationData("91110000802100433B"));
        assertTrue(
                checkAndParse.check("914403001922038216"),
                "全数字的代码校验出错"
        );
        assertTrue(
                checkAndParse.check("91100000100003962T"),
                "登记管理机关行政区划码为100000的代码校验出错"
        );
        // 加权和除以31余0时校验码为0
        assertTrue(
                checkAndParse.check("9111000080210043L0"),
                "校验码为0的代码校验出错"
        );
        assertFalse(
                checkAndParse.check("91110000802100433C"),
                "这个应该是错误的校验码"
        );
        // 忽略大小写，小写的代码同样通过校验
        assertTrue(
                checkAndParse.check("91110000802100433b"),
                "小写的代码应忽略大小写通过校验"
        );
        assertTrue(
                checkAndParse.check("91350100m000100y43"),
                "主体标识码含小写字母的代码应忽略大小写通过校验"
        );
        assertEquals(
                "9111**********433b",
                checkAndParse.desensitizationData("91110000802100433b"),
                "小写代码的脱敏结果应保留原大小写"
        );
        assertFalse(
                checkAndParse.check("91O10000802100433B"),
                "字符集之外的字母O不通过校验"
        );
        assertFalse(
                checkAndParse.check("91A10000802100433B"),
                "行政区划码出现非数字不通过校验"
        );
        assertFalse(
                checkAndParse.check("91110000802100433"),
                "位数不足不通过校验"
        );
        assertFalse(
                checkAndParse.check("91110000802100433BB"),
                "位数超出不通过校验"
        );
        assertFalse(
                checkAndParse.check(""),
                "空串不通过校验"
        );
        Assertions.assertThrows(RuntimeException.class, () -> System.out.println("null:" + checkAndParse.desensitizationData(null)));
        System.out.println("null:" + checkAndParse.desensitizationData(null, true));
        Assertions.assertThrows(RuntimeException.class, () -> checkAndParse.desensitizationData("91110000802100433C"));
        // 校验码错误的跟紧邻字母数字的不会被解析出来，小写的按原样解析出来
        List<String> result = checkAndParse.parse("统一社会信用代码91110000802100433B，\n" +
                "全数字代码914403001922038216，\n" +
                "校验码错误的91110000802100433C，\n" +
                "小写的91110000802100433b，\n" +
                "紧邻字母数字的GB914403001922038216\n");
        System.out.println(result);
        assertEquals(
                Arrays.asList("91110000802100433B", "914403001922038216", "91110000802100433b"),
                result
        );
        // 重复的代码排重后只解析一次
        assertEquals(
                Collections.singletonList("91110000802100433B"),
                checkAndParse.parse("91110000802100433B 91110000802100433B")
        );
        // 排重按字符串字面值进行，仅大小写不同的代码视为两个
        assertEquals(
                Arrays.asList("91110000802100433B", "91110000802100433b"),
                checkAndParse.parse("91110000802100433B 91110000802100433b")
        );
    }

    @Test
    void testTyshxydmCheckSum() {
        BaseCheckAndParse checkAndParse = CheckAndParseFactory.find(Constant.CHECK_TYSHXYDM);
        // 任意的17位前缀在字符集中有且只有一个合法校验码，其全小写形态同样通过校验
        String charSet = "0123456789ABCDEFGHJKLMNPQRTUWXY";
        Random random = new Random(20261230L);
        for (int n = 0; n < 100; n++) {
            StringBuilder sb = new StringBuilder(17);
            for (int i = 0; i < 17; i++) {
                if (i >= 2 && i < 8) {
                    // 第3~8位为6位数字
                    sb.append((char) ('0' + random.nextInt(10)));
                } else {
                    sb.append(charSet.charAt(random.nextInt(charSet.length())));
                }
            }
            int count = 0;
            String valid = null;
            for (int i = 0; i < charSet.length(); i++) {
                if (checkAndParse.check(sb.toString() + charSet.charAt(i))) {
                    count++;
                    valid = String.valueOf(charSet.charAt(i));
                }
            }
            assertEquals(1, count, "前17位" + sb + "应有且只有一个合法校验码");
            // 忽略大小写，全小写形态同样通过校验
            assertTrue(
                    checkAndParse.check((sb.toString() + valid).toLowerCase(Locale.ROOT)),
                    "前17位" + sb + "的全小写形态应通过校验"
            );
        }
    }

}