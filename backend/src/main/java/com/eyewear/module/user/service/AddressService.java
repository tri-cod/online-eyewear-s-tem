package com.eyewear.module.user.service;

import com.eyewear.module.user.dto.AddressResponse;
import com.eyewear.module.user.dto.AddressSaveRequest;

import java.util.List;

public interface AddressService {
    AddressResponse create(Long userId, AddressSaveRequest request);
    List<AddressResponse> getMyAddresses(Long userId);
    AddressResponse update(Long userId, Long id, AddressSaveRequest request);
    void delete(Long userId, Long id);
}

