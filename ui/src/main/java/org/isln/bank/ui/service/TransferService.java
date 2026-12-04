package org.isln.bank.ui.service;

import lombok.RequiredArgsConstructor;

import org.isln.transfer.client.TransferApi;
import org.isln.transfer.model.TransferRequest;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;

@Service
@RequiredArgsConstructor
public class TransferService {
    private final TransferApi transferApi;

    public void transfer(Long value, String from, String to) {
        transferApi.transfer(new TransferRequest().to(to).from(from).amount(value));
    }
}
