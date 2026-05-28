package cn.wilmar.acrc.domain;

import lombok.Getter;
import java.util.Objects;

/**
 * 集团-客户 对
 */
@Getter
public class GroupCustomerPair {
    private String grpDesc;
    private String customer;

    public GroupCustomerPair(String grpDesc, String customer) {
        this.grpDesc = grpDesc;
        this.customer = customer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GroupCustomerPair that = (GroupCustomerPair) o;
        return Objects.equals(grpDesc, that.grpDesc) && Objects.equals(customer, that.customer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(grpDesc, customer);
    }
}