package com.cl.dao;

import com.cl.entity.ShangjiaEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.ShangjiaView;

/**
 * 商家 DAO
 */
public interface ShangjiaDao extends BaseMapper<ShangjiaEntity> {

    List<ShangjiaView> selectListView(@Param("ew") Wrapper<ShangjiaEntity> wrapper);

    List<ShangjiaView> selectListView(Pagination page, @Param("ew") Wrapper<ShangjiaEntity> wrapper);

    ShangjiaView selectView(@Param("ew") Wrapper<ShangjiaEntity> wrapper);
}
