package com.cl.entity.view;

import com.cl.entity.ShangjiaEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;
import java.io.Serializable;

/**
 * 商家
 * 后端返回视图实体辅助类
 */
@TableName("shangjia")
public class ShangjiaView extends ShangjiaEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public ShangjiaView() {
    }

    public ShangjiaView(ShangjiaEntity shangjiaEntity) {
        try {
            BeanUtils.copyProperties(this, shangjiaEntity);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }
}
