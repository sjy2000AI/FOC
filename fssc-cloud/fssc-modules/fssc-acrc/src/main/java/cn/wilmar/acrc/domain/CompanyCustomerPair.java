package cn.wilmar.acrc.domain;

import lombok.Getter;
import java.util.Objects;

/**
 * 公司-客户 对
 */
@Getter
public class CompanyCustomerPair {
    private String bukrs;
    private String customer;

    public CompanyCustomerPair(String bukrs, String customer) {
        this.bukrs = bukrs;
        this.customer = customer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompanyCustomerPair that = (CompanyCustomerPair) o;
        return Objects.equals(bukrs, that.bukrs) && Objects.equals(customer, that.customer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bukrs, customer);
    }
}