package org.example.test_fin.common;

public final class Constants {
    private Constants() {}
    public static final String ROLE_BUYER = "BUYER";
    public static final String ROLE_SELLER = "SELLER";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final int USER_NORMAL = 1;
    public static final int USER_BANNED = 0;
    public static final int USER_PENDING = 2;
    public static final int GOODS_PENDING = 0;
    public static final int GOODS_ON_SALE = 1;
    public static final int GOODS_OFF = 2;
    public static final int GOODS_SOLD = 3;
    public static final int GOODS_VIOLATION = 4;
    public static final int GOODS_RESERVED = 5;
    public static final int ORDER_UNPAID = 0;
    public static final int ORDER_UNSHIPPED = 1;
    public static final int ORDER_UNRECEIVED = 2;
    public static final int ORDER_FINISHED = 3;
    public static final int ORDER_CANCELLED = 4;
    public static final int ORDER_DISPUTE = 5;
}