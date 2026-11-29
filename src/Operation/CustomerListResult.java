package Operation;

import java.util.List;
import model.Customer;

public class CustomerListResult {

    private List<Customer> customerList;
    private int currentPage;
    private int totalPages;

    public CustomerListResult(
            List<Customer> customerList,
            int currentPage,
            int totalPages) {

        this.customerList = customerList;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    public List<Customer> getCustomerList() {
        return customerList;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
