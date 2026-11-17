package com.geektext.dto;

import java.math.BigDecimal;

public record DiscountRequest(String publisher, BigDecimal discountPercent) { }