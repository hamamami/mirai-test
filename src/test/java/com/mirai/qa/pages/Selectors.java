package com.mirai.qa.pages;

public final class Selectors {

    // Home / Login
    public static final String VISITOR_SETTING = ".mt-5";
    public static final String CONNEXION_BUTTON = ".space-y-5";
    public static final String BY_EMAIL_BUTTON = "[alt='Email logo']";
    public static final String EMAIL_SUBMIT = "[data-test-id='site-email-input-submit-button']";
    public static final String LOGGED_USER = "span.mt-10";
    public static final String SUB_MENU = "ul.hidden";
    public static final String SUB_MENU_ITEMS = "ul.hidden li";

    // Mobile-only variants: the mobile navigation is visually distinct.
    public static final String MOBILE_LOGGED_USER = "div.mt-28 span";
    public static final String MOBILE_SUB_MENU_ITEMS = ".mt-3 a";

    // Shop
    public static final String BUY_BUTTON = ".DetailsModal_modal__price_button__lwdUM";

    // Payment modal
    public static final String PAYMENT_IFRAME = "iframe[allowpaymentrequest]";
    public static final String PAYMENT_WIDGET_IFRAME = "iframe.xpaystation-widget-lightbox-content-iframe";
    public static final String CARD_NUMBER_INPUT = "input[autocomplete='cc-number']";
    public static final String CARD_FRAME_MARKER = "elements-inner-accessory-target";

    public static String itemImage(String personaName) {
        return "img[src*='" + personaName + "']";
    }

    public static String otpInput(int index) {
        return "input[data-index='" + index + "']";
    }

    private Selectors() {}
}
