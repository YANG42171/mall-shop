package com.mall.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.mall.common.BusinessException;
import com.mall.dto.GoodsQueryDTO;
import com.mall.dto.GoodsSaveDTO;
import com.mall.entity.Category;
import com.mall.entity.Goods;
import com.mall.entity.GoodsSpec;
import com.mall.mapper.CategoryMapper;
import com.mall.mapper.GoodsMapper;
import com.mall.mapper.GoodsSpecMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class GoodsService {

    private final GoodsMapper goodsMapper;
    private final GoodsSpecMapper specMapper;
    private final CategoryMapper categoryMapper;

    public GoodsService(GoodsMapper goodsMapper, GoodsSpecMapper specMapper, CategoryMapper categoryMapper) {
        this.goodsMapper = goodsMapper;
        this.specMapper = specMapper;
        this.categoryMapper = categoryMapper;
    }

    public PageInfo<Goods> page(GoodsQueryDTO query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        List<Goods> list = goodsMapper.selectPage(query);
        return new PageInfo<>(list);
    }

    public Goods detail(Long id) {
        Goods goods = goodsMapper.findById(id);
        if (goods == null) throw new BusinessException("商品不存在");
        goods.setSpecs(specMapper.findByGoodsId(id));
        return goods;
    }

    public List<Category> categories() {
        return categoryMapper.findAll();
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(GoodsSaveDTO dto) {
        Goods goods = new Goods();
        goods.setId(dto.getId());
        goods.setCategoryId(dto.getCategoryId());
        goods.setGoodsName(dto.getGoodsName());
        goods.setBrand(dto.getBrand());
        goods.setSubtitle(dto.getSubtitle());
        goods.setMainImage(dto.getMainImage());
        goods.setDetail(dto.getDetail());
        goods.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());

        if (dto.getId() == null) {
            goodsMapper.insert(goods);
        } else {
            goodsMapper.update(goods);
            specMapper.deleteByGoodsId(goods.getId());
        }

        List<GoodsSaveDTO.SpecDTO> specs = dto.getSpecs();
        if (specs == null || specs.isEmpty()) {
            GoodsSpec spec = new GoodsSpec();
            spec.setGoodsId(goods.getId());
            spec.setSpecName("默认规格");
            spec.setPrice(dto.getPrice());
            spec.setStock(dto.getStock() == null ? 0 : dto.getStock());
            spec.setSkuCode("SKU-" + goods.getId() + "-DEFAULT");
            specMapper.insert(spec);
        } else {
            for (GoodsSaveDTO.SpecDTO s : specs) {
                GoodsSpec spec = new GoodsSpec();
                spec.setGoodsId(goods.getId());
                spec.setSpecName(s.getSpecName());
                spec.setPrice(s.getPrice());
                spec.setStock(s.getStock() == null ? 0 : s.getStock());
                spec.setSkuCode(s.getSkuCode() == null ? "SKU-" + goods.getId() + "-" + System.nanoTime() : s.getSkuCode());
                specMapper.insert(spec);
            }
        }
    }

    public void updateStatus(Long id, Integer status) {
        goodsMapper.updateStatus(id, status);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        specMapper.deleteByGoodsId(id);
        goodsMapper.deleteById(id);
    }
}
