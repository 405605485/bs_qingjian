UPDATE `menu`
SET `menujson` =
'[
  {
    "backMenu": [
      {
        "child": [
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"全部订单","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除","修改"],"menu":"未支付订单","menuJump":"未支付","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"已支付订单","menuJump":"已支付","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"待取货订单","menuJump":"待核销","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除"],"menu":"已完成订单","menuJump":"已完成","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除"],"menu":"已取消订单","menuJump":"已取消","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除"],"menu":"已退款订单","menuJump":"已退款","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除","确认收货"],"menu":"已发货订单","menuJump":"已发货","tableName":"orders"}
        ],
        "fontClass":"icon-common39",
        "menu":"订单管理",
        "unicode":"&#xeeba;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-form","buttons":["新增","查看","修改","删除","查看评论"],"menu":"商品信息","menuJump":"列表","tableName":"shangpinxinxi"}
        ],
        "fontClass":"icon-common5",
        "menu":"商品信息管理",
        "unicode":"&#xedae;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-news","buttons":["新增","查看","修改","删除"],"menu":"商品类型","menuJump":"列表","tableName":"shangpinleixing"}
        ],
        "fontClass":"icon-common39",
        "menu":"商品类型管理",
        "unicode":"&#xeeba;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-time","buttons":["新增","查看","修改","删除"],"menu":"用户","menuJump":"列表","tableName":"yonghu"}
        ],
        "fontClass":"icon-user8",
        "menu":"用户管理",
        "unicode":"&#xef9e;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-camera","buttons":["新增","查看","修改","删除"],"menu":"商家","menuJump":"列表","tableName":"shangjia"}
        ],
        "fontClass":"icon-common43",
        "menu":"商家管理",
        "unicode":"&#xef27;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-camera","buttons":["查看","修改"],"menu":"管理员","menuJump":"列表","tableName":"users"}
        ],
        "fontClass":"icon-common43",
        "menu":"管理员管理",
        "unicode":"&#xef27;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-shop","buttons":["新增","查看","修改","删除"],"menu":"轮播图","menuJump":"列表","tableName":"config"}
        ],
        "fontClass":"icon-common7",
        "menu":"轮播图管理",
        "unicode":"&#xedb4;"
      }
    ],
    "frontMenu": [
      {
        "child": [
          {"appFrontIcon":"cuIcon-full","buttons":["查看评论"],"fontClass":"icon-common44","menu":"商品信息","menuJump":"列表","tableName":"shangpinxinxi","unicode":"&#xef28;"}
        ],
        "fontClass":"icon-common44",
        "menu":"商品信息管理",
        "unicode":"&#xef28;"
      }
    ],
    "hasBackLogin":"是",
    "hasBackRegister":"否",
    "hasFrontLogin":"否",
    "hasFrontRegister":"否",
    "roleName":"管理员",
    "tableName":"users"
  },

  {
    "backMenu": [
      {
        "child": [
          {"appFrontIcon":"cuIcon-full","buttons":["查看"],"menu":"商品展示","menuJump":"列表","tableName":"shangpinxinxi"}
        ],
        "fontClass":"icon-common44",
        "menu":"商品商城",
        "unicode":"&#xef28;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"全部订单","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除","修改"],"menu":"未支付订单","menuJump":"未支付","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"已支付订单","menuJump":"已支付","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除"],"menu":"已完成订单","menuJump":"已完成","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除"],"menu":"已取消订单","menuJump":"已取消","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除"],"menu":"已退款订单","menuJump":"已退款","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除","确认收货"],"menu":"已发货订单","menuJump":"已发货","tableName":"orders"}
        ],
        "fontClass":"icon-common39",
        "menu":"订单管理",
        "unicode":"&#xeeba;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-taxi","buttons":["新增","查看","修改","删除"],"menu":"地址","menuJump":"列表","tableName":"address"}
        ],
        "fontClass":"icon-common29",
        "menu":"地址管理",
        "unicode":"&#xee2e;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-newshot","buttons":["新增","查看","修改","删除"],"menu":"购物车","menuJump":"列表","tableName":"cart"}
        ],
        "fontClass":"icon-common2",
        "menu":"购物车管理",
        "unicode":"&#xeda4;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-phone","buttons":["新增","查看","修改","删除"],"menu":"我的收藏","menuJump":"1","tableName":"storeup"}
        ],
        "fontClass":"icon-common4",
        "menu":"我的收藏管理",
        "unicode":"&#xedab;"
      }
    ],
    "frontMenu": [
      {
        "child": [
          {"appFrontIcon":"cuIcon-full","buttons":["查看评论"],"fontClass":"icon-common44","menu":"商品信息","menuJump":"列表","tableName":"shangpinxinxi","unicode":"&#xef28;"}
        ],
        "fontClass":"icon-common44",
        "menu":"商品信息",
        "unicode":"&#xef28;"
      }
    ],
    "hasBackLogin":"是",
    "hasBackRegister":"否",
    "hasFrontLogin":"是",
    "hasFrontRegister":"是",
    "roleName":"用户",
    "tableName":"yonghu"
  },

  {
    "backMenu": [
      {
        "child": [
          {"appFrontIcon":"cuIcon-form","buttons":["新增","查看","修改","删除","查看评论"],"menu":"商品信息","menuJump":"列表","tableName":"shangpinxinxi"}
        ],
        "fontClass":"icon-common5",
        "menu":"商品管理",
        "unicode":"&#xedae;"
      },
      {
        "child": [
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"全部订单","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","删除","修改"],"menu":"未支付订单","menuJump":"未支付","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","核销"],"menu":"已支付订单","menuJump":"已支付","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看","核销完成"],"menu":"待核销订单","menuJump":"待核销","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"已完成订单","menuJump":"已完成","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"已取消订单","menuJump":"已取消","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"已退款订单","menuJump":"已退款","tableName":"orders"},
          {"appFrontIcon":"cuIcon-goodsnew","buttons":["查看"],"menu":"已发货订单","menuJump":"已发货","tableName":"orders"}
        ],
        "fontClass":"icon-common39",
        "menu":"订单管理",
        "unicode":"&#xeeba;"
      }
    ],
    "frontMenu": [],
    "hasBackLogin":"是",
    "hasBackRegister":"否",
    "hasFrontLogin":"否",
    "hasFrontRegister":"否",
    "roleName":"商家",
    "tableName":"shangjia"
  }
]'
WHERE `id` = 1;