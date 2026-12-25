package com.equivalentaccess.core.constants;

/** Defaults of shop files. */
public final class ShopConstants {
    /** The icon of a shop or category that names none. */
    public static final String DEFAULT_ICON = "minecraft:book";

    /** Where a shop's tab goes when its file does not say. */
    public static final int DEFAULT_ORDER = 30;

    /** A rounding remainder this small does not cost a whole extra EMC. */
    public static final double PRICE_NOISE = 1e-9;

    private ShopConstants() {}
}
