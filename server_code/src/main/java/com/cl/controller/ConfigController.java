
package com.cl.controller;


import java.util.Arrays;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cl.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.ConfigEntity;
import com.cl.service.ConfigService;
import com.cl.service.RedisCacheService;
import com.cl.utils.MPUtil;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.ValidatorUtils;

/**
 * 登录相关
 */
@RequestMapping("config")
@RestController
public class ConfigController{
	
	@Autowired
	private ConfigService configService;

	@Autowired
	private RedisCacheService redisCacheService;

	@Value("${app.cache.config-ttl-seconds:600}")
	private long configTtlSeconds;

	/**
     * 列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,ConfigEntity config){
        EntityWrapper<ConfigEntity> ew = new EntityWrapper<ConfigEntity>();
    	PageUtils page = configService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, config), params), params));
        return R.ok().put("data", page);
    }
    
	/**
     * 列表
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,ConfigEntity config){
        String cacheKey = redisCacheService.key(RedisCacheService.CONFIG_PREFIX + "list:", params);
        return redisCacheService.getOrLoad(cacheKey, configTtlSeconds, () -> {
        EntityWrapper<ConfigEntity> ew = new EntityWrapper<ConfigEntity>();
    	PageUtils page = configService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, config), params), params));
        return R.ok().put("data", page);
        });
    }

    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") String id){
        String cacheKey = redisCacheService.key(RedisCacheService.CONFIG_PREFIX + "info:", id);
        return redisCacheService.getOrLoad(cacheKey, configTtlSeconds, () -> {
        ConfigEntity config = configService.selectById(id);
        return R.ok().put("data", config);
        });
    }
    
    /**
     * 详情
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") String id){
        String cacheKey = redisCacheService.key(RedisCacheService.CONFIG_PREFIX + "detail:", id);
        return redisCacheService.getOrLoad(cacheKey, configTtlSeconds, () -> {
        ConfigEntity config = configService.selectById(id);
        return R.ok().put("data", config);
        });
    }
    
    /**
     * 根据name获取信息
     */
    @RequestMapping("/info")
    public R infoByName(@RequestParam String name){
        String cacheKey = redisCacheService.key(RedisCacheService.CONFIG_PREFIX + "name:", name);
        return redisCacheService.getOrLoad(cacheKey, configTtlSeconds, () -> {
        ConfigEntity config = configService.selectOne(new EntityWrapper<ConfigEntity>().eq("name", "faceFile"));
        return R.ok().put("data", config);
        });
    }
    
    /**
     * 保存
     */
    @PostMapping("/save")
    public R save(@RequestBody ConfigEntity config){
//    	ValidatorUtils.validateEntity(config);
    	configService.insert(config);
    	evictConfigCache();
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody ConfigEntity config){
        evictConfigCache();
//        ValidatorUtils.validateEntity(config);
        configService.updateById(config);//全部更新
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
    	configService.deleteBatchIds(Arrays.asList(ids));
    	evictConfigCache();
        return R.ok();
    }

    private void evictConfigCache() {
        redisCacheService.evictByPrefix(RedisCacheService.CONFIG_PREFIX);
    }
}
