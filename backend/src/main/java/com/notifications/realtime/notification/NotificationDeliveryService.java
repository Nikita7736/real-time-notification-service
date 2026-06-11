package com.notifications.realtime.notification;

import com.notifications.realtime.notification.dto.NotificationEventDto;

public interface NotificationDeliveryService {
    void deliverFromEvent(NotificationEventDto event);
}
