package domain.customer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CustomerRepository {
    private final List<Customer> customers = new ArrayList<>();

    public void add(Customer customer) {
        if (customer == null || findById(customer.getId()) != null) {
            throw new IllegalArgumentException("고객이 없거나 ID가 중복됩니다.");
        }
        customers.add(customer);
    }

    public Customer findById(int id) {
        for (Customer customer : customers) {
            if (customer.getId() == id) return customer;
        }
        return null;
    }

    public List<Customer> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(customers));
    }

    public int size() { return customers.size(); }
}
