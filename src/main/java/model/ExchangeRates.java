package model;

import java.math.BigDecimal;

public class ExchangeRates {
    private int id;
    private Currency baseCurrency;
    private Currency targetCurrency;
    private BigDecimal rate;

    public ExchangeRates(int id, Currency baseCurrencyId, Currency targetCurrencyId, BigDecimal rate) {
        this.id = id;
        this.baseCurrency = baseCurrencyId;
        this.targetCurrency = targetCurrencyId;
        this.rate = rate;
    }

    public ExchangeRates(Currency baseCurrencyId, Currency targetCurrencyId, BigDecimal rate) {
        this.baseCurrency = baseCurrencyId;
        this.targetCurrency = targetCurrencyId;
        this.rate = rate;
    } // удалить?

    public int getId() {
        return id;
    }

    public Currency getBaseCurrency() {
        return baseCurrency;
    }

    public Currency getTargetCurrency() {
        return targetCurrency;
    }

    public BigDecimal getRate() {
        return rate;
    }

    @Override
    public String toString() {
        return String.format("""
                {
                "id": %s,
                "baseCurrency": %s,
                "targetCurrency": %s,
                "rate": %s
                }
                """,getId(), getBaseCurrency(), getTargetCurrency(),getRate());
    }
}
