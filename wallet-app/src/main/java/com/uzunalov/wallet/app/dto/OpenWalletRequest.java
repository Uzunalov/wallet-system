package com.uzunalov.wallet.app.dto;

import java.math.BigDecimal;

public record OpenWalletRequest(String owner, BigDecimal initialBalance, String currency) {}
