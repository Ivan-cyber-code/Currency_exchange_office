package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exeption.CurrencyNotFoundException;
import exeption.ExchangeNotFoundExсeption;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import model.Exchange;
import service.CurrencyService;
import service.ExchangeService;
import util.ResponseUtils;
import util.StringUtil;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {
    private final ExchangeRatesServlet exchangeRatesServlet = new ExchangeRatesServlet();
    private final ObjectMapper mapper = new ObjectMapper();
    private final CurrencyService currencyService = new CurrencyService();
    private final ExchangeService echangeService = new ExchangeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String baseCurrencyCode = req.getParameter("from");
        String targetCurrencyCode = req.getParameter("to");
        String amountString = req.getParameter("amount");

        if (StringUtil.isBlank(baseCurrencyCode, targetCurrencyCode, amountString) || exchangeRatesServlet.isCyrrenciesValidCode(baseCurrencyCode, targetCurrencyCode)) {
            ResponseUtils.sendError(resp, mapper, 400, "error: invalid body request");
            return;
        }
        Currency baseCurrency;
        Currency targetCurrency;
        BigDecimal amount = new BigDecimal(amountString);

        try {
            baseCurrency=currencyService.getCurrencyCode(baseCurrencyCode);
            targetCurrency=currencyService.getCurrencyCode(targetCurrencyCode);
        } catch (CurrencyNotFoundException e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: cyrrencies not found");
            return;
        }
        Exchange exchange = null;
        try {
            exchange = echangeService.getExchange(baseCurrency,targetCurrency,amount);
        } catch (ExchangeNotFoundExсeption e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: exchange not found");
        }
        ResponseUtils.sendError(resp, mapper, 200, "success");
        mapper.writeValue(resp.getWriter(), exchange);
    }
}
