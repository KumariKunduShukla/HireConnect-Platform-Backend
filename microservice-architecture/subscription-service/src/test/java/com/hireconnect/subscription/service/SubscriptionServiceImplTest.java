package com.hireconnect.subscription.service;

import com.hireconnect.subscription.entity.Subscription;
import com.hireconnect.subscription.repository.InvoiceRepository;
import com.hireconnect.subscription.repository.SubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SubscriptionServiceImplTest {

    @Mock
    private SubscriptionRepository subRepo;

    @Mock
    private InvoiceRepository invoiceRepo;

    @InjectMocks
    private SubscriptionServiceImpl subscriptionService;

    @Test
    void getSubscriptionsByRecruiter_Success() {
        Subscription sub1 = new Subscription();
        sub1.setRecruiterId(10);
        Subscription sub2 = new Subscription();
        sub2.setRecruiterId(10);

        when(subRepo.findByRecruiterId(10)).thenReturn(Arrays.asList(sub1, sub2));

        List<Subscription> result = subscriptionService.getSubscriptionsByRecruiter(10);

        assertEquals(2, result.size());
    }

    @Test
    void getAllSubscriptions_Success() {
        Subscription sub1 = new Subscription();
        Subscription sub2 = new Subscription();

        when(subRepo.findAll()).thenReturn(Arrays.asList(sub1, sub2));

        List<Subscription> result = subscriptionService.getAllSubscriptions();

        assertEquals(2, result.size());
    }
}
