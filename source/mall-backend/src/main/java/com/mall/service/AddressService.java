package com.mall.service;

import cn.dev33.satoken.stp.StpUtil;
import com.mall.common.BusinessException;
import com.mall.dto.AddressDTO;
import com.mall.entity.Address;
import com.mall.mapper.AddressMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AddressService {

    private final AddressMapper addressMapper;

    public AddressService(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    private Long userId() {
        return StpUtil.getLoginIdAsLong();
    }

    public List<Address> list() {
        return addressMapper.listByUser(userId());
    }

    public void save(AddressDTO dto) {
        Long uid = userId();
        Address a = new Address();
        a.setId(dto.getId());
        a.setUserId(uid);
        a.setReceiver(dto.getReceiver());
        a.setPhone(dto.getPhone());
        a.setProvince(dto.getProvince());
        a.setCity(dto.getCity());
        a.setDistrict(dto.getDistrict());
        a.setDetail(dto.getDetail());
        a.setIsDefault(dto.getIsDefault() == null ? 0 : dto.getIsDefault());

        if (a.getIsDefault() == 1) addressMapper.clearDefault(uid);
        if (dto.getId() == null) {
            addressMapper.insert(a);
        } else {
            if (addressMapper.findByIdAndUser(dto.getId(), uid) == null) {
                throw new BusinessException("地址不存在");
            }
            addressMapper.update(a);
        }
    }

    public void delete(Long id) {
        addressMapper.delete(id, userId());
    }

    public void setDefault(Long id) {
        Long uid = userId();
        if (addressMapper.findByIdAndUser(id, uid) == null) throw new BusinessException("地址不存在");
        addressMapper.clearDefault(uid);
        addressMapper.setDefault(id, uid);
    }
}
