package org.isln.transfer.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationClient {
    public void sendTransferNotification(String from, String to, long amount) {
        // todo implement
    }
}
