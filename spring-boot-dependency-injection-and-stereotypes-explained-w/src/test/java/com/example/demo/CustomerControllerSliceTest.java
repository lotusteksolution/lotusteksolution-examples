package com.example.demo;

import java.util.Optional;

import com.example.demo.controller.CustomerController;
import com.example.demo.repository.Customer;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.service.CustomerService;
import com.example.demo.service.RegisterCustomer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerSliceTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CustomerService customerService;

    @MockitoBean
    RegisterCustomer registerCustomer;

    @Test
    void loadsTheControllerButNoRepository(@Autowired ApplicationContext context) throws Exception {
        when(customerService.find(1)).thenReturn(Optional.of(new Customer("Alice", "alice@example.com")));

        mvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"));

        assertThat(context.getBeanNamesForType(CustomerRepository.class)).isEmpty();
    }
}
