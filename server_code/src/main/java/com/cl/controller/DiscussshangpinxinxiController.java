package com.cl.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.entity.DiscussshangpinxinxiEntity;
import com.cl.entity.view.DiscussshangpinxinxiView;
import com.cl.security.CurrentUserService;
import com.cl.service.DiscussshangpinxinxiService;
import com.cl.service.NotificationService;
import com.cl.utils.InputSanitizer;
import com.cl.utils.MPUtil;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * ???????????
 * ?????
 */
@RestController
@RequestMapping("/discussshangpinxinxi")
public class DiscussshangpinxinxiController {
    @Autowired
    private DiscussshangpinxinxiService discussshangpinxinxiService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CurrentUserService currentUserService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, DiscussshangpinxinxiEntity discussshangpinxinxi, HttpServletRequest request) {
        if (discussshangpinxinxi.getStatus() == null) {
            discussshangpinxinxi.setStatus(1);
        }
        EntityWrapper<DiscussshangpinxinxiEntity> ew = new EntityWrapper<DiscussshangpinxinxiEntity>();
        PageUtils page = discussshangpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, discussshangpinxinxi), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, DiscussshangpinxinxiEntity discussshangpinxinxi, HttpServletRequest request) {
        if (discussshangpinxinxi.getStatus() == null) {
            discussshangpinxinxi.setStatus(1);
        }
        EntityWrapper<DiscussshangpinxinxiEntity> ew = new EntityWrapper<DiscussshangpinxinxiEntity>();
        PageUtils page = discussshangpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, discussshangpinxinxi), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list(DiscussshangpinxinxiEntity discussshangpinxinxi) {
        EntityWrapper<DiscussshangpinxinxiEntity> ew = new EntityWrapper<DiscussshangpinxinxiEntity>();
        ew.allEq(MPUtil.allEQMapPre(discussshangpinxinxi, "discussshangpinxinxi"));
        return R.ok().put("data", discussshangpinxinxiService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(DiscussshangpinxinxiEntity discussshangpinxinxi) {
        EntityWrapper<DiscussshangpinxinxiEntity> ew = new EntityWrapper<DiscussshangpinxinxiEntity>();
        ew.allEq(MPUtil.allEQMapPre(discussshangpinxinxi, "discussshangpinxinxi"));
        DiscussshangpinxinxiView discussshangpinxinxiView = discussshangpinxinxiService.selectView(ew);
        return R.ok("?????????????????").put("data", discussshangpinxinxiView);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        DiscussshangpinxinxiEntity discussshangpinxinxi = discussshangpinxinxiService.selectView(new EntityWrapper<DiscussshangpinxinxiEntity>().eq("id", id));
        return R.ok().put("data", discussshangpinxinxi);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        DiscussshangpinxinxiEntity discussshangpinxinxi = discussshangpinxinxiService.selectView(new EntityWrapper<DiscussshangpinxinxiEntity>().eq("id", id));
        return R.ok().put("data", discussshangpinxinxi);
    }

    @RequestMapping("/save")
    @Transactional
    public R save(@RequestBody DiscussshangpinxinxiEntity discussshangpinxinxi, HttpServletRequest request) {
        return createComment(discussshangpinxinxi, request);
    }

    @RequestMapping("/add")
    @Transactional
    public R add(@RequestBody DiscussshangpinxinxiEntity discussshangpinxinxi, HttpServletRequest request) {
        return createComment(discussshangpinxinxi, request);
    }

    @RequestMapping("/update")
    @Transactional
    @IgnoreAuth
    public R update(@RequestBody DiscussshangpinxinxiEntity discussshangpinxinxi, HttpServletRequest request) {
        if (StringUtils.isNotBlank(discussshangpinxinxi.getContent())) {
            discussshangpinxinxi.setContent(InputSanitizer.sanitizeNullableText(discussshangpinxinxi.getContent()));
        }
        if (StringUtils.isNotBlank(discussshangpinxinxi.getReply())) {
            discussshangpinxinxi.setReply(InputSanitizer.sanitizeNullableText(discussshangpinxinxi.getReply()));
        }
        discussshangpinxinxiService.updateById(discussshangpinxinxi);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        discussshangpinxinxiService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @IgnoreAuth
    @RequestMapping("/autoSort")
    public R autoSort(@RequestParam Map<String, Object> params, DiscussshangpinxinxiEntity discussshangpinxinxi, HttpServletRequest request, String pre) {
        params.put("sort", "id");
        params.put("order", "desc");
        if (discussshangpinxinxi.getStatus() == null) {
            discussshangpinxinxi.setStatus(1);
        }
        EntityWrapper<DiscussshangpinxinxiEntity> ew = new EntityWrapper<DiscussshangpinxinxiEntity>();
        PageUtils page = discussshangpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, discussshangpinxinxi), params), params));
        return R.ok().put("data", page);
    }

    private R createComment(DiscussshangpinxinxiEntity payload, HttpServletRequest request) {
        payload.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        payload.setContent(InputSanitizer.sanitizeNullableText(payload.getContent()));
        payload.setReply(InputSanitizer.sanitizeNullableText(payload.getReply()));

        if (payload.getUserid() == null) {
            payload.setUserid(currentUserService.requireUserId());
        }
        if (StringUtils.isBlank(payload.getNickname())) {
            String name = currentUserService.getUsernameOrEmpty();
            payload.setNickname(StringUtils.isNotBlank(name) ? name : "ÓÃ»§");
        }
        if (payload.getStatus() == null) {
            payload.setStatus(1);
        }

        if (payload.getParentId() == null && payload.getParentid() != null) {
            payload.setParentId(payload.getParentid());
        }

        if (payload.getParentId() != null && payload.getParentId() > 0) {
            DiscussshangpinxinxiEntity parent = discussshangpinxinxiService.selectById(payload.getParentId());
            if (parent == null) {
                return R.error("???????????");
            }
            payload.setRootId(parent.getRootId() == null || parent.getRootId() == 0 ? parent.getId() : parent.getRootId());
            payload.setLevel(parent.getLevel() == null ? 2 : parent.getLevel() + 1);
            payload.setReplyToUserId(parent.getUserid());
            payload.setReplyToUserName(parent.getNickname());

            if (parent.getUserid() != null && !parent.getUserid().equals(payload.getUserid())) {
                notificationService.sendToUser(
                    parent.getUserid(),
                    "???",
                    payload.getUserid(),
                    "comment",
                    "??????????",
                    "?????????????????",
                    "discussshangpinxinxi",
                    parent.getId()
                );
            }
        } else {
            payload.setRootId(payload.getId());
            payload.setLevel(1);
        }

        discussshangpinxinxiService.insert(payload);
        return R.ok();
    }
}

