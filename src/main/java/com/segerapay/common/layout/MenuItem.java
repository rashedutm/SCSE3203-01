package com.segerapay.common.layout;

/** One link in the sidebar. icon = a Bootstrap Icons name, e.g. "wallet2" (see icons.getbootstrap.com). */
public record MenuItem(String label, String url, String icon) {}
