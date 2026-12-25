package service;

import exeption.exchangeRatesNotFoundException;
import model.Currency;
import model.Exchange;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class ExchangeService {
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();

    public Exchange getExchange(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        try {
            return calculateExchangeRateScenarioA(baseCurrency,targetCurrency,amount);
        } catch (exchangeRatesNotFoundException e) {
            try {
                return calculateExchangeRateScenarioB(baseCurrency,targetCurrency,amount);
            } catch (exchangeRatesNotFoundException a) {
                return calculateExchangeRateScenarioC(baseCurrency,targetCurrency,amount);
            }
        }
    }

    private Exchange calculateExchangeRateScenarioC(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        List<ExchangeRate> exchangeRatesTargetCurrencyByBaseCurrency = exchangeRatesService.getExchangeRatesByTargetCurrency(baseCurrency);
        List<ExchangeRate> exchangeRatesTargetCurrencyByTargetCurrency = exchangeRatesService.getExchangeRatesByTargetCurrency(targetCurrency);
        List<ExchangeRate> exchangeRatesForScenarioC = exchangeRatesService.getExchangeRatesForScenarioC(exchangeRatesTargetCurrencyByBaseCurrency, exchangeRatesTargetCurrencyByTargetCurrency);
        return createdExchangeByScenarioC(baseCurrency, targetCurrency, amount, exchangeRatesForScenarioC);
    }

    private Exchange createdExchangeByScenarioC(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, List<ExchangeRate> exchangeRatesForScenarioC) {
        BigDecimal rate = calculateRate(exchangeRatesForScenarioC);
        return createExchange(baseCurrency,targetCurrency,amount,rate);
    }

    private BigDecimal calculateRate(List<ExchangeRate> exchangeRatesForScenarioC) {
        return exchangeRatesForScenarioC.get(1).rate().divide(exchangeRatesForScenarioC.get(0).rate(), 2, RoundingMode.HALF_UP);
    }

    private Exchange calculateExchangeRateScenarioB(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRate exchangeRateReverse = exchangeRatesService.getExchangeRatesByCode(targetCurrency.code(),baseCurrency.code());
        return createExchangeReverse(baseCurrency,targetCurrency,amount, exchangeRateReverse);
    }

    private BigDecimal convert(BigDecimal amount, BigDecimal rate) {
        return  rate.multiply(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private Exchange calculateExchangeRateScenarioA(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRate exchangeRate = exchangeRatesService.getExchangeRatesByCode(baseCurrency.code(), targetCurrency.code());
        return createExchange(baseCurrency,targetCurrency,amount, exchangeRate.rate());
    }

    private Exchange createExchange(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, BigDecimal rate) {
        return new Exchange(baseCurrency, targetCurrency, rate, amount, convert(amount, rate));
    }

    private Exchange createExchangeReverse(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, ExchangeRate exchangeRate) {
        BigDecimal rate = BigDecimal.ONE.divide(exchangeRate.rate(), 2, RoundingMode.HALF_UP);
        BigDecimal convertedAmount = convert(amount, rate);
        return new Exchange(baseCurrency, targetCurrency, rate, amount, convertedAmount);
    }
}
