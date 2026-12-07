package dto;

public record CurrencyDTO(Long id, String code, String name, String sign) {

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
