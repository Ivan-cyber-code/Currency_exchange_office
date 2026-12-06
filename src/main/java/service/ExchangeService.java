package service;

import exeption.ExchangeRatesNotFoundExсeption;
import model.Currency;
import model.Exchange;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
        List<ExchangeRate> exchangeRateTargetCurrencyByBaseCurrency = exchangeRatesService.getExchangeRatesByTargetCurrency(baseCurrency);
        List<ExchangeRate> exchangeRateTargetCurrencyByTargetCurrency = exchangeRatesService.getExchangeRatesByTargetCurrency(targetCurrency);
        List<ExchangeRate> exchangeRatesforScenarioC = exchangeRatesService.getExchangeRatesforScanarioC(exchangeRateTargetCurrencyByBaseCurrency, exchangeRateTargetCurrencyByTargetCurrency);
        return createdExchangeByScenarioC(baseCurrency, targetCurrency, amount, exchangeRatesforScenarioC);
    }

    private Exchange createdExchangeByScenarioC(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, List<ExchangeRate> exchangeRatesforScenarioC) {
        BigDecimal rate = calculateRate(baseCurrency,targetCurrency,exchangeRatesforScenarioC);
        return createExchange(baseCurrency,targetCurrency,amount,rate);
    }

    private BigDecimal calculateRate(Currency baseCurrency, Currency targetCurrency, List<ExchangeRate> exchangeRatesforScenarioC) {
        return exchangeRatesforScenarioC.get(1).getRate().divide(exchangeRatesforScenarioC.get(0).getRate(), 2, RoundingMode.HALF_UP);
    }

    private Exchange calculateExchangeRateScenarioB(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRate exchangeRateReverse = exchangeRatesService.getExchangeRatesByCode(targetCurrency.getCode(),baseCurrency.getCode());
        return createExchangeReverse(baseCurrency,targetCurrency,amount, exchangeRateReverse);
    }

    private BigDecimal convert(BigDecimal amount, BigDecimal rate) {
        return  rate.multiply(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private Exchange calculateExchangeRateScenarioA(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRate exchangeRate = exchangeRatesService.getExchangeRatesByCode(baseCurrency.getCode(), targetCurrency.getCode());
        return createExchange(baseCurrency,targetCurrency,amount, exchangeRate.getRate());
    }

    private Exchange createExchange(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, BigDecimal rate) {
        return new Exchange(baseCurrency, targetCurrency, rate, amount, convert(amount, rate));
    }

    private Exchange createExchangeReverse(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, ExchangeRate exchangeRate) {
        BigDecimal rate = BigDecimal.ONE.divide(exchangeRate.getRate(), 2, RoundingMode.HALF_UP);
        BigDecimal convertedAmount = convert(amount, rate);
        return new Exchange(baseCurrency, targetCurrency, rate, amount, convertedAmount);
    }
}
