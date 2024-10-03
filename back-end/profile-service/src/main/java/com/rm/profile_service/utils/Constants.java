package com.rm.profile_service.utils;

import java.math.MathContext;

public class Constants {
    public static final String PUBLIC_REQUEST_MAPPING_PREFIX = "/public/api";
    public static final String PRIVATE_REQUEST_MAPPING_PREFIX = "/private/api";
    public static final String REQUEST_MAPPING_PREFIX = "/api";
    public static final String VERSION_API_V1 = "/v1";
    public static final String LOCALE_VN = "vi_VN";
    public static final String TIMEZONE_VN = "Asia/Ho_Chi_Minh";
    public static final MathContext MATH_CONTEXT = MathContext.UNLIMITED;

    public enum STATUS {
        ACTIVE(1),
        IN_ACTIVE(0);

        public final int value;

        STATUS(int value) {
            this.value = value;
        }
    }
}
