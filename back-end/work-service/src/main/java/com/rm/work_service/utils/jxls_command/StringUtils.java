package com.rm.work_service.utils.jxls_command;

import java.text.DecimalFormat;

public class StringUtils {
    private static final DecimalFormat decimalFormat = new DecimalFormat("#,##0.##");

    public String intToRoman(int number) {
//creating array of place values
        String[] thousands = {"", "M", "MM", "MMM"};
        String[] hundreds = {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"};
        String[] tens = {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"};
        String[] units = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};
        return thousands[number / 1000] + hundreds[(number % 1000) / 100] + tens[(number % 100) / 10] + units[number % 10];
    }

    public String formatNumber(Number value) {
        if (value == null) {
            return "";
        } else {
            DecimalFormat decimalFormat = new DecimalFormat("#,##0.##########");
            return decimalFormat.format(value);
        }
    }

    public static String staticFormatNumber(Number value, int precision) {
        if (value == null) {
            return "";
        } else {
            DecimalFormat decimalFormat = new DecimalFormat("#,##0." + "#".repeat(Math.max(0, precision)));
            return decimalFormat.format(value);
        }
    }

    public static String staticFormatNumber(Number value, int precision, String nullAlt) {
        if (value == null) {
            return nullAlt;
        } else {
            DecimalFormat decimalFormat = new DecimalFormat("#,##0." + "#".repeat(Math.max(0, precision)));
            return decimalFormat.format(value);
        }
    }

    public static String staticFormatNumber(Number value) {
        if (value == null) {
            return "";
        } else {
            return StringUtils.decimalFormat.format(value);
        }
    }

    public String formatNumber(Number value, int precision) {
        if (value == null) {
            return "";
        } else {
            DecimalFormat decimalFormat = new DecimalFormat("#,##0." + "#".repeat(Math.max(0, precision)));
            return decimalFormat.format(value);
        }
    }

    public String formatNumber(Number value, int precision, String nullAlt) {
        if (value == null) {
            return nullAlt;
        } else {
            DecimalFormat decimalFormat = new DecimalFormat("#,##0." + "#".repeat(Math.max(0, precision)));
            return decimalFormat.format(value);
        }
    }

    public String formatPercentNumber(Number value) {
        if (value == null) {
            return "";
        } else {
            DecimalFormat decimalFormat = new DecimalFormat("#,##0.##");
            return decimalFormat.format(value) + "%";
        }
    }
}
