package service;

import exeption.ExchangeRatesNotFoundExсeption;
import model.Currency;
import model.Exchange;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.util.List;

public class ExchangeService {
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();

    public Exchange getExchange(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRate exchangeRate;
        Exchange exchange;
        try {
            return calculateExchangeRateScenarioA(baseCurrency,targetCurrency,amount);
        } catch (ExchangeRatesNotFoundExсeption e) {
            try {
                return calculateExchangeRateScenarioB(baseCurrency,targetCurrency,amount);
            } catch (ExchangeRatesNotFoundExсeption a) {
                return calculateExchangeRateScenarioC(baseCurrency,targetCurrency,amount);
            }
        }
    }

    private Exchange calculateExchangeRateScenarioC(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        List<ExchangeRate> exchangeRateTargetCurrencyBaseCurrency = exchangeRatesService.getExchangeRatesByTargetCurrency(baseCurrency);
        List<ExchangeRate> exchangeRateTargetCurrencyTargetCurrency = exchangeRatesService.getExchangeRatesByTargetCurrency(targetCurrency);
        List<ExchangeRate> exchangeRatesforScenarioC = exchangeRatesService.getExchangeRatesforScanarioC(exchangeRateTargetCurrencyBaseCurrency, exchangeRateTargetCurrencyTargetCurrency);
        return createdExchangByScanarioC(baseCurrency, targetCurrency, amount, exchangeRatesforScenarioC);
    }

    private Exchange createdExchangByScanarioC(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, List<ExchangeRate> exchangeRatesforScenarioC) {
        return null;
    }

    private Exchange calculateExchangeRateScenarioB(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRate exchangeRateReverse = exchangeRatesService.getExchangeRatesByCode(targetCurrency.getCode(),baseCurrency.getCode());
        return createExchangeReverse(baseCurrency,targetCurrency,amount, exchangeRateReverse);
    }

    private BigDecimal convert(BigDecimal amount, BigDecimal rate) {
        return  rate.multiply(amount);
    }

    private Exchange calculateExchangeRateScenarioA(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRate exchangeRate = exchangeRatesService.getExchangeRatesByCode(baseCurrency.getCode(), targetCurrency.getCode());
        return createExchange(baseCurrency,targetCurrency,amount, exchangeRate);
    }

    private Exchange createExchange(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, ExchangeRate exchangeRate) {
        return new Exchange(baseCurrency, targetCurrency, exchangeRate.getRate(), amount, convert(amount, exchangeRate.getRate()));
    }

    private Exchange createExchangeReverse(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, ExchangeRate exchangeRate) {
        return new Exchange(baseCurrency, targetCurrency, BigDecimal.ONE.divide(exchangeRate.getRate()), amount, convert(amount, exchangeRate.getRate()));
    }
}
