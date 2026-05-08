package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.UserAddress;
import com.ecommerce.onlineshopping.repository.UserAddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserAddressService {

    @Autowired
    private UserAddressRepository userAddressRepository;

    public Result<List<UserAddress>> getAddressList(Long userId) {
        if (userId == null) return Result.error("用户ID不能为空");
        return Result.success(userAddressRepository.findByUserIdOrderByIsDefaultDescCreateTimeDesc(userId));
    }

    public Result<UserAddress> getAddressDetail(Long userId, Long addressId) {
        if (userId == null) return Result.error("用户ID不能为空");
        if (addressId == null) return Result.error("地址ID不能为空");
        Optional<UserAddress> addressOpt = userAddressRepository.findById(addressId);
        if (addressOpt.isPresent() && addressOpt.get().getUserId().equals(userId)) {
            return Result.success(addressOpt.get());
        }
        return Result.error("地址不存在或无权访问");
    }

    @Transactional
    public Result<String> addAddress(Long userId, UserAddress address) {
        if (userId == null) return Result.error("用户ID不能为空");
        address.setUserId(userId);
        
        // If it's the first address, set as default
        List<UserAddress> existing = userAddressRepository.findByUserId(userId);
        if (existing.isEmpty()) {
            address.setIsDefault(1);
        } else if (address.getIsDefault() == 1) {
            // If new address is set as default, unset others
            unsetOtherDefaults(userId);
        } else {
            address.setIsDefault(0);
        }
        
        userAddressRepository.save(address);
        return Result.success("添加成功", null);
    }

    @Transactional
    public Result<String> updateAddress(Long userId, UserAddress address) {
        if (userId == null) return Result.error("用户ID不能为空");
        if (address == null) return Result.error("参数不完整");
        Long addressId = address.getId();
        if (addressId == null) return Result.error("地址ID不能为空");
        
        Optional<UserAddress> existingOpt = userAddressRepository.findById(addressId);
        if (!existingOpt.isPresent()) {
            return Result.error("地址不存在或无权操作");
        }
        
        UserAddress existing = existingOpt.get();
        if (!userId.equals(existing.getUserId())) {
            return Result.error("地址不存在或无权操作");
        }

        existing.setReceiverName(address.getReceiverName());
        existing.setPhone(address.getPhone());
        existing.setAddress(address.getAddress());
        
        if (address.getIsDefault() != null && address.getIsDefault() == 1 && (existing.getIsDefault() == null || existing.getIsDefault() != 1)) {
            unsetOtherDefaults(userId);
            existing.setIsDefault(1);
        } else if (address.getIsDefault() != null && address.getIsDefault() == 0 && existing.getIsDefault() != null && existing.getIsDefault() == 1) {
             existing.setIsDefault(0);
        }
        
        userAddressRepository.save(existing);
        return Result.success("更新成功", null);
    }

    @Transactional
    public Result<String> deleteAddress(Long userId, Long addressId) {
        if (userId == null) return Result.error("用户ID不能为空");
        if (addressId == null) return Result.error("地址ID不能为空");
        
        Optional<UserAddress> existingOpt = userAddressRepository.findById(addressId);
        if (!existingOpt.isPresent()) {
            return Result.error("地址不存在或无权操作");
        }
        
        UserAddress deletedAddress = existingOpt.get();
        if (!userId.equals(deletedAddress.getUserId())) {
            return Result.error("地址不存在或无权操作");
        }
        
        userAddressRepository.delete(deletedAddress);
        
        // If deleted was default, set another one as default
        if (deletedAddress.getIsDefault() == 1) {
            List<UserAddress> remaining = userAddressRepository.findByUserIdOrderByIsDefaultDescCreateTimeDesc(userId);
            if (!remaining.isEmpty()) {
                UserAddress newDefault = remaining.get(0);
                newDefault.setIsDefault(1);
                userAddressRepository.save(newDefault);
            }
        }
        
        return Result.success("删除成功", null);
    }

    @Transactional
    public Result<String> setDefault(Long userId, Long addressId) {
        if (userId == null) return Result.error("用户ID不能为空");
        if (addressId == null) return Result.error("地址ID不能为空");
        
        Optional<UserAddress> existingOpt = userAddressRepository.findById(addressId);
        if (!existingOpt.isPresent()) {
            return Result.error("地址不存在或无权操作");
        }
        
        UserAddress address = existingOpt.get();
        if (!userId.equals(address.getUserId())) {
            return Result.error("地址不存在或无权操作");
        }
        
        unsetOtherDefaults(userId);
        address.setIsDefault(1);
        userAddressRepository.save(address);
        
        return Result.success("设置成功", null);
    }

    private void unsetOtherDefaults(Long userId) {
        List<UserAddress> addresses = userAddressRepository.findByUserId(userId);
        for (UserAddress addr : addresses) {
            if (addr.getIsDefault() != null && addr.getIsDefault() == 1) {
                addr.setIsDefault(0);
                userAddressRepository.save(addr);
            }
        }
    }
}
