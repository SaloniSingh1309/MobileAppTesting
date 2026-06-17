package com.mobiletest.enums;

public enum Platform {

    ANDROID,
    IOS;

    public static Platform fromString(String value) {

        if (value == null) {
            return ANDROID;
        }

        switch (value.trim().toLowerCase()) {
            case "ios":
                return IOS;

            case "android":
            default:
                return ANDROID;
        }
    }
}