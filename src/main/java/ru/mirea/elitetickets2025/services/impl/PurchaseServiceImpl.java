package ru.mirea.elitetickets2025.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mirea.elitetickets2025.dao.*;
import ru.mirea.elitetickets2025.dto.*;
import ru.mirea.elitetickets2025.entities.*;
import ru.mirea.elitetickets2025.exceptions.BadRequestException;
import ru.mirea.elitetickets2025.exceptions.ConflictException;
import ru.mirea.elitetickets2025.exceptions.ForbiddenException;
import ru.mirea.elitetickets2025.exceptions.ResourceNotFoundException;
import ru.mirea.elitetickets2025.models.enums.OrderStatuses;
import ru.mirea.elitetickets2025.services.PurchaseService;
import ru.mirea.elitetickets2025.services.TicketService;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final EventDao eventDao;
    private final CustomerDao customerDao;
    private final TicketDao ticketDao;
    private final OrderHistoryDao orderHistoryDao;
    private final TransactionDao transactionDao;
    private final TicketService ticketService;

    @Override
    @Transactional
    public PurchaseResponse purchaseTicket(PurchaseRequest request, UUID customerId) {
        // Получение события
        Event event = eventDao.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Событие не найдено: " + request.getEventId()));

        // Проверка: событие активно
        if (event.getStartTime().isBefore(Instant.now())) {
            throw new BadRequestException("Событие уже началось или завершено");
        }

        // Проверка: тариф существует для события
        EventTierInfo tierInfo = eventDao.findTierInfo(request.getEventId(), request.getTierId())
                .orElseThrow(() -> new ConflictException("Тариф не доступен для данного события"));

        TicketTier ticketTier = eventDao.findTicketTierById(request.getTierId())
                .orElseThrow(() -> new ResourceNotFoundException("Тариф не найден: " + request.getTierId()));

        // Проверка: есть свободные места
        int soldTickets = ticketDao.countByEventId(request.getEventId());
        int ticketLimit = event.getTicketLimit() != null ? event.getTicketLimit() : Integer.MAX_VALUE;

        if (soldTickets + request.getQuantity() > ticketLimit) {
            throw new BadRequestException("Недостаточно свободных мест. Доступно: " + (ticketLimit - soldTickets));
        }

        // Получение клиента
        Customer customer = customerDao.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден: " + customerId));

        // Создание билетов
        Ticket lastTicket = null;
        for (int i = 0; i < request.getQuantity(); i++) {
            lastTicket = ticketDao.createTicket(event, customer, ticketTier, tierInfo.getPrice());

            // Создание OrderHistory (имитируем успешную оплату)
            orderHistoryDao.createOrderHistory(event, customer, lastTicket, OrderStatuses.PAYMENT_SUCCESS);

            // Создание Transaction
            transactionDao.createTransaction(lastTicket, customer);
        }

        // Обновление лимита билетов
        if (event.getTicketLimit() != null) {
            event.setTicketLimit(event.getTicketLimit() - request.getQuantity());
            eventDao.save(event);
        }

        // Генерация изображения билета
        ticketService.generateTicketImage(lastTicket.getId());

        // Формирование ответа
        String imageUrl = "/api/v1/tickets/" + lastTicket.getId() + "/image";

        return new PurchaseResponse(lastTicket.getId(), imageUrl, Instant.now());
    }

    @Override
    @Transactional
    public CancelResponse cancelOrder(CancelRequest request, UUID customerId) {
        // Получение билета
        Ticket ticket = ticketDao.findById(request.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("Билет не найден: " + request.getTicketId()));

        // Проверка владельца
        if (!ticket.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("Билет не принадлежит пользователю");
        }

        // Проверка: билет не использован
        if (Boolean.TRUE.equals(ticket.getIsRedeem())) {
            throw new ForbiddenException("Нельзя отменить использованный билет");
        }

        // Проверка: до начала события > 24 часа
        Event event = ticket.getEvent();
        Duration timeToEvent = Duration.between(Instant.now(), event.getStartTime());
        if (timeToEvent.toHours() <= 24) {
            throw new ForbiddenException("Нельзя отменить билет менее чем за 24 часа до начала события");
        }

        // Получение OrderHistory
        OrderHistory orderHistory = orderHistoryDao.findByTicketId(request.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("История заказа не найдена"));

        // Проверка статуса
        if (orderHistory.getOrderStatus() != OrderStatuses.PAYMENT_SUCCESS) {
            throw new ForbiddenException("Заказ не может быть отменён");
        }

        // Обновление статуса
        orderHistory.setOrderStatus(OrderStatuses.CANCELED);
        orderHistoryDao.save(orderHistory);

        // Удаление транзакции
        transactionDao.deleteByTicketId(request.getTicketId());

        // Возврат лимита билетов
        if (event.getTicketLimit() != null) {
            event.setTicketLimit(event.getTicketLimit() + 1);
            eventDao.save(event);
        }

        // Формирование ответа (в реальном приложении - асинхронный возврат средств)
        return new CancelResponse(UUID.randomUUID(), ticket.getPrice(), Instant.now());
    }

    @Override
    public HistoryResponse getOrderHistory(UUID customerId) {
        List<OrderHistory> orders = orderHistoryDao.findByCustomerId(customerId);

        if (orders.isEmpty()) {
            throw new ResourceNotFoundException("Заказы не найдены");
        }

        List<OrderDto> orderDtos = new ArrayList<>();
        for (OrderHistory order : orders) {
            Ticket ticket = order.getTicket();
            Event event = order.getEvent();

            TierInfoDto tierDto = null;
            if (ticket.getTier() != null) {
                Optional<EventTierInfo> tierInfo = eventDao.findTierInfo(event.getId(), ticket.getTier().getId());
                tierDto = new TierInfoDto(
                        ticket.getTier().getId(),
                        ticket.getTier().getTierTitle(),
                        tierInfo.map(EventTierInfo::getPrice).orElse(ticket.getPrice()),
                        tierInfo.map(EventTierInfo::getTierDesc).orElse(null)
                );
            }

            OrderDto dto = new OrderDto(
                    ticket.getId(),
                    event.getId(),
                    event.getTitle(),
                    order.getOrderTime(),
                    order.getOrderStatus(),
                    tierDto
            );
            orderDtos.add(dto);
        }

        return new HistoryResponse(orderDtos);
    }
}

