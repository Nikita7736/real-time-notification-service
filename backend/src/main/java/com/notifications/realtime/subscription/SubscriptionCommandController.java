package com.notifications.realtime.subscription;

import com.notifications.realtime.subscription.dto.SubscriptionChangeRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subscriptions")
public class SubscriptionCommandController {

    private final SubscriptionRegistryService subscriptionRegistryService;

    public SubscriptionCommandController(SubscriptionRegistryService subscriptionRegistryService) {
        this.subscriptionRegistryService = subscriptionRegistryService;
    }

    @PostMapping("/subscribe")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void subscribe(@Valid @RequestBody SubscriptionChangeRequest request) {
        subscriptionRegistryService.subscribe(request.userId(), request.topicKey());
    }

    @PostMapping("/unsubscribe")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void unsubscribe(@Valid @RequestBody SubscriptionChangeRequest request) {
        subscriptionRegistryService.unsubscribe(request.userId(), request.topicKey());
    }
}
