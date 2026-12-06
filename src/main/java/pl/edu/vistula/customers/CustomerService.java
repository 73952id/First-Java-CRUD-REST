package pl.edu.vistula.customers;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.util.List;
import java.util.Optional;

@Service
@Validated
public class CustomerService {
    private static final Sort CUSTOMER_ORDER = Sort.by("name", "id");

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> findAll() {
        return repository.findAll(CUSTOMER_ORDER);
    }

    public long count() {
        return repository.count();
    }

    public List<Customer> findByName(String name) {
        return name == null || name.isBlank()
            ? findAll()
            : repository.findByNameContainingIgnoreCase(name.strip(), CUSTOMER_ORDER);
    }

    public Optional<Customer> findById(long id) {
        return repository.findById(id);
    }

    public Customer save(@Valid Customer customer) {
        return repository.save(customer);
    }

    public void delete(Customer customer) {
        repository.deleteById(customer.getId());
    }

    @Transactional
    public Optional<Customer> update(long id, @Valid Customer replacement) {
        return repository.findById(id).map(customer -> {
            customer.setName(replacement.getName());
            customer.setEmail(replacement.getEmail());
            customer.setCompany(replacement.getCompany());
            return customer;
        });
    }

    @Transactional
    public boolean deleteById(long id) {
        return repository.findById(id).map(customer -> {
            repository.delete(customer);
            return true;
        }).orElse(false);
    }
}
