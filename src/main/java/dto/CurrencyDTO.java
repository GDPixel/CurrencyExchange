package dto;

import model.Currency;

public record CurrencyDTO(Long id, String code, String name, String sign) {

    public static CurrencyDTO from(Currency currency) {
        return new CurrencyDTO(currency.getId(), currency.getCode(), currency.getFullName(), currency.getSign());
    }

    @Override
    public String toString() {
        return "CurrencyDTO{" +
               "id=" + id +
               ", code='" + code + '\'' +
               ", name='" + name + '\'' +
               ", sign='" + sign + '\'' +
               '}';
    }
}
