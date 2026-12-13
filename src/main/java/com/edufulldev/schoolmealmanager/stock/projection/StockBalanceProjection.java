package com.edufulldev.schoolmealmanager.stock.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface StockBalanceProjection {

    UUID getFoodId();

    String getFoodName();
    String getFoodCode();
    String getMeasurementUnit();

    BigDecimal getBalance();
}
