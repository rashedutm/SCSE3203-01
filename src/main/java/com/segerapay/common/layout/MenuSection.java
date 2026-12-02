package com.segerapay.common.layout;

import java.util.List;

/** A group of sidebar links owned by one subsystem / team member. */
public record MenuSection(String title, String owner, List<MenuItem> items) {}
