package com.graduation.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.delivery.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
