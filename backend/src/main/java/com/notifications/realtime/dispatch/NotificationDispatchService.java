package com.notifications.realtime.dispatch;

import com.notifications.realtime.notification.dto.NotificationEventDto;

public interface NotificationDispatchService {
    void dispatch(NotificationEventDto event);
}
