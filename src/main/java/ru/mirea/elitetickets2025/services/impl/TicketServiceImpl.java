package ru.mirea.elitetickets2025.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mirea.elitetickets2025.dao.EventDao;
import ru.mirea.elitetickets2025.dao.TicketDao;
import ru.mirea.elitetickets2025.dto.RedeemRequest;
import ru.mirea.elitetickets2025.dto.RedeemResponse;
import ru.mirea.elitetickets2025.dto.TicketRequest;
import ru.mirea.elitetickets2025.dto.TicketResponse;
import ru.mirea.elitetickets2025.entities.Event;
import ru.mirea.elitetickets2025.entities.Ticket;
import ru.mirea.elitetickets2025.exceptions.BadRequestException;
import ru.mirea.elitetickets2025.exceptions.ForbiddenException;
import ru.mirea.elitetickets2025.exceptions.GoneException;
import ru.mirea.elitetickets2025.exceptions.ResourceNotFoundException;
import ru.mirea.elitetickets2025.services.TicketService;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketDao ticketDao;
    private final EventDao eventDao;
    private final RedisTemplate<String, byte[]> redisTemplate;

    private static final String TICKET_IMAGE_KEY_PREFIX = "ticket:image:";
    private static final long TICKET_IMAGE_TTL_HOURS = 24;
    private static final long TICKET_IMAGE_EXTEND_TTL_HOURS = 1;

    @Override
    public TicketResponse getTicket(TicketRequest request) {
        // Получение билета
        Ticket ticket = ticketDao.findById(request.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("Билет не найден: " + request.getTicketId()));

        // Проверка владельца
        if (!ticket.getCustomer().getId().equals(request.getAccountId())) {
            throw new ForbiddenException("Билет не принадлежит пользователю");
        }

        // Проверка соответствия события
        if (!ticket.getEvent().getId().equals(request.getEventId())) {
            throw new ForbiddenException("Билет не соответствует указанному событию");
        }

        // Проверка: билет не использован
        if (Boolean.TRUE.equals(ticket.getIsRedeem())) {
            throw new GoneException("Билет уже использован");
        }

        // Получение изображения из Redis или генерация
        String cacheKey = TICKET_IMAGE_KEY_PREFIX + request.getTicketId();
        byte[] imageData = redisTemplate.opsForValue().get(cacheKey);

        if (imageData != null) {
            // Продлить TTL
            redisTemplate.expire(cacheKey, TICKET_IMAGE_EXTEND_TTL_HOURS, TimeUnit.HOURS);
        } else {
            // Генерация изображения
            imageData = generateTicketImage(request.getTicketId());
        }

        return new TicketResponse(imageData, "image/png", Instant.now());
    }

    @Override
    @Transactional
    public RedeemResponse redeemTicket(RedeemRequest request) {
        // Получение билета
        Ticket ticket = ticketDao.findById(request.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("Билет не найден: " + request.getTicketId()));

        // Проверка соответствия события
        if (!ticket.getEvent().getId().equals(request.getEventId())) {
            return new RedeemResponse(false, "Билет не соответствует указанному событию");
        }

        // Проверка: билет не использован
        if (Boolean.TRUE.equals(ticket.getIsRedeem())) {
            throw new ForbiddenException("Билет уже использован");
        }

        // Проверка времени события
        Event event = ticket.getEvent();
        Instant now = Instant.now();

        if (now.isBefore(event.getStartTime())) {
            throw new BadRequestException("Событие ещё не началось");
        }

        if (event.getEndTime() != null && now.isAfter(event.getEndTime())) {
            throw new BadRequestException("Событие уже завершено");
        }

        // Обновление билета
        ticket.setIsRedeem(true);
        ticket.setRedeemedBy(Instant.now());
        ticketDao.save(ticket);

        return new RedeemResponse(true, "Билет успешно использован");
    }

    @Override
    public byte[] generateTicketImage(UUID ticketId) {
        Ticket ticket = ticketDao.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Билет не найден: " + ticketId));

        Event event = ticket.getEvent();

        try {
            // Создание изображения билета
            int width = 600;
            int height = 300;
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();

            // Настройка качества рендеринга
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Фон
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, height);

            // Рамка
            g2d.setColor(new Color(70, 130, 180));
            g2d.setStroke(new BasicStroke(4));
            g2d.drawRect(10, 10, width - 20, height - 20);

            // Заголовок
            g2d.setColor(new Color(25, 25, 112));
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            g2d.drawString("ELITE TICKETS", 200, 50);

            // Название события
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            g2d.drawString("Событие: " + event.getTitle(), 30, 90);

            // Дата и время
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                    .withZone(ZoneId.systemDefault());
            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            g2d.drawString("Дата: " + formatter.format(event.getStartTime()), 30, 120);

            // Место
            if (event.getAddress() != null) {
                g2d.drawString("Место: " + event.getAddress().getAddressName(), 30, 145);
            }

            // Тариф
            if (ticket.getTier() != null) {
                g2d.drawString("Тариф: " + ticket.getTier().getTierTitle(), 30, 170);
            }

            // Цена
            g2d.drawString("Цена: " + ticket.getPrice() + " руб.", 30, 195);

            // ID билета
            g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
            g2d.setColor(Color.GRAY);
            g2d.drawString("ID: " + ticketId, 30, 270);

            // QR-код placeholder
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.fillRect(450, 100, 120, 120);
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            g2d.drawString("QR CODE", 480, 165);

            g2d.dispose();

            // Конвертация в байты
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            byte[] imageBytes = baos.toByteArray();

            // Сохранение в Redis
            String cacheKey = TICKET_IMAGE_KEY_PREFIX + ticketId;
            redisTemplate.opsForValue().set(cacheKey, imageBytes, Duration.ofHours(TICKET_IMAGE_TTL_HOURS));

            return imageBytes;

        } catch (IOException e) {
            throw new RuntimeException("Ошибка генерации изображения билета", e);
        }
    }
}

