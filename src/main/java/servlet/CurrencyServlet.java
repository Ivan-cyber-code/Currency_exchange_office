package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exeption.CurrencyAlreadyExistsException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import service.CurrencyService;
import util.ResponseUtils;
import util.StringUtil;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/currencies")
public class CurrencyServlet extends HttpServlet {
    private final CurrencyService currencyService = new CurrencyService();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Currency> currencyList = currencyService.getAllCurrencies();
        objectMapper.writeValue(resp.getWriter(), currencyList);

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        Currency currencyResult;
        String name = req.getParameter("name");
        String code = req.getParameter("code");
        String sign = req.getParameter("sign");
        if (StringUtil.isBlank(name) || StringUtil.isBlank(code) || StringUtil.isBlank(sign)) {
            ResponseUtils.sendResponse(resp, objectMapper, 400, "Error: a required filed for creating currency is missing");
            return;
        }
        if (StringUtil.isValidCodeCurrency(code)) {
            ResponseUtils.sendResponse(resp, objectMapper, 400, "Error: the code is invalid");
            return;
        }

        Currency currency = new Currency(0, code, name, sign); // присвоить значение
        try {
            currencyResult = currencyService.insertCurrency(currency);
        } catch (CurrencyAlreadyExistsException e) {
            ResponseUtils.sendResponse(resp, objectMapper, 409, "Error: this currency already exists");
            return;
        } catch (SQLException e) {
            ResponseUtils.sendResponse(resp, objectMapper, 500, "Error: a problem at the database interaction level");
            return;
        }
        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), currencyResult);
    }
}
