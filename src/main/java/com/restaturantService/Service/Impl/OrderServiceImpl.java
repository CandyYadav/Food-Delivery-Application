package com.restaturantService.Service.Impl;

import com.restaturantService.Service.OrderService;
import com.restaturantService.dto.OrderRequest;
import com.restaturantService.dto.OrderResponse;
import com.restaturantService.entity.Customer;
import com.restaturantService.entity.MenuItem;
import com.restaturantService.entity.Order;
import com.restaturantService.exception.BadRequestNotFoundException;
import com.restaturantService.exception.NotFoundException;
import com.restaturantService.repository.CustomerRepository;
import com.restaturantService.repository.MenuItemRepository;
import com.restaturantService.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    private final ModelMapper modelMapper;

    private final CustomerRepository customerRepository;

    private final MenuItemRepository menuItemRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ModelMapper modelMapper,
                            CustomerRepository customerRepository,
                            MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.modelMapper = modelMapper;
        this.customerRepository = customerRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public OrderResponse create(OrderRequest request, Integer customerId) {
        log.info("Inside service layer :: implement the create api");
        Order order = modelMapper.map(request, Order.class);
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(customerId).orElseThrow(() -> new NotFoundException("customerId not found with id" + customerId));
        order.setCustomer(customer);
        List<MenuItem> menuItemList = menuItemRepository.findAllById(request.getMenuItems());
        if (menuItemList.isEmpty()) {
            throw new BadRequestNotFoundException("menuItemIdNotFound with id " + request.getMenuItems());
        }
        order.setMenuItems(menuItemList);
        order.setOrderDate(LocalDateTime.now());
        order = orderRepository.save(order);
        return modelMapper.map(order, OrderResponse.class);
    }

    @Override
    public OrderResponse update(Integer id, OrderRequest request) {
        log.info("inside service layer :: implement the update api");
        Order order = orderRepository.findByIdAndIsDeletedIsFalse(id)
                .orElseThrow(() -> new NotFoundException("order id not found with id " + id));
        modelMapper.map(request, order);
        Order order1 = orderRepository.save(order);
        return modelMapper.map(order1, OrderResponse.class);
    }

    @Override
    public OrderResponse get(Integer id) {
        log.info("inside service layer :: implement the get api here ");
        Order order = orderRepository.findByIdAndIsDeletedIsFalse(id)
                .orElseThrow(() -> new NotFoundException("Order id  not found with id " + id));
        return modelMapper.map(order, OrderResponse.class);
    }

    @Override
    public List<OrderResponse> getAll() {
        log.info("inside service layer :: implement the get all api");
        List<Order> orderList = orderRepository.findAllByIsDeletedFalse();
        return modelMapper.map(orderList, new TypeToken<List<OrderResponse>>() {
        }.getType());
    }

    @Override
    public void delete(Integer id) {
        log.info("inside service layer :: implement the delete api");
        Order order = orderRepository.findByIdAndIsDeletedIsFalse(id)
                .orElseThrow(() -> new NotFoundException("order id not found with  id " + id));
        order.setDeleted(true);
        orderRepository.save(order);
    }

}
