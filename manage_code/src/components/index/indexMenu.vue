<template>
	<div>
		<el-scrollbar wrap-class="scrollbar-wrapper" class="menu_scrollbar">
			<el-menu :default-openeds="[]" :unique-opened="false" default-active="0" class="menu_view"
				:collapse="collapse">
				<el-sub-menu index="0" @click="menuHandler('')">
					<template #title>
						<i class="iconfont icon-zhuye2" v-if="collapse?true:true"></i>
						<span>首页</span>
					</template>
				</el-sub-menu>
				<template v-for=" (item,index) in menuList.backMenu" :key="item.menu">
					<el-sub-menu :index="index+2+''" v-if="item.child&&item.child.length&&item.child[0].tableName!='orders'">
						<template #title>
							<i class="iconfont" :class="item.fontClass" v-if="collapse?true:true"></i>
							<span>{{ item.menu }}</span>
						</template>
						<el-menu-item class="menu_item_view" v-for=" (child,sort) in item.child" :key="sort"
							:index="(index+2)+'-'+sort"
							@click="menuHandler(child.tableName,child.menuJump)">{{ child.menu }}
						</el-menu-item>
					</el-sub-menu>
				</template>
				<el-sub-menu index="100" @click="menuHandler('orders')" v-if="btnAuth('orders','查看')">
					<template #title>
						<i class="iconfont" :class="orderIcon" v-if="collapse?true:true"></i>
						<span>商品订单</span>
					</template>
				</el-sub-menu>
			</el-menu>
		</el-scrollbar>
	</div>
</template>

<script setup>
	import menu from '@/utils/menu'
	import { ref, toRefs, getCurrentInstance, nextTick } from 'vue'
	const context = getCurrentInstance()?.appContext.config.globalProperties
	const props = defineProps({ collapse: Boolean })
	const { collapse } = toRefs(props)
	const menuList = ref({ backMenu: [] })
	const role = ref('')
	const orderIcon = ref('')
	const btnAuth = (e, a) => context?.$toolUtil.isAuth(e, a)

	const applyMenus = (menus) => {
		if (!menus || !Array.isArray(menus) || !menus.length) return
		role.value = context?.$toolUtil.storageGet('role')
		let matched = null
		for (let i = 0; i < menus.length; i++) {
			if (menus[i].roleName === role.value) { matched = menus[i]; break }
		}
		if (!matched) return
		menuList.value = matched
		if (matched.backMenu) {
			for (let x in matched.backMenu) {
				if (matched.backMenu[x].child && matched.backMenu[x].child.length && matched.backMenu[x].child[0].tableName === 'orders') {
					orderIcon.value = matched.backMenu[x].fontClass || ''; break
				}
			}
		}
	}

	const fetchMenusFromApi = async () => {
		try {
			const res = await context?.$http({ url: 'menu/list', method: 'get', params: { page: 1, limit: 1, sort: 'id' } })
			const rawMenuJson = res?.data?.data?.list?.[0]?.menujson || '[]'
			const parsed = JSON.parse(rawMenuJson)
			if (Array.isArray(parsed) && parsed.length) {
				context?.$toolUtil.storageSet('menus', JSON.stringify(parsed))
				return parsed
			}
		} catch (e) {}
		return null
	}

	const init = async () => {
		let menus = menu.list()
		if (!menus || !menus.length) menus = await fetchMenusFromApi()
		applyMenus(menus)
		if (!menuList.value.backMenu || !menuList.value.backMenu.length) {
			menus = await fetchMenusFromApi()
			applyMenus(menus)
		}
		if (!menuList.value.backMenu || !menuList.value.backMenu.length) {
			setTimeout(async () => {
				const retryMenus = await fetchMenusFromApi()
				if (retryMenus) applyMenus(retryMenus)
			}, 800)
		}
	}

	const menuHandler = (name, menuJump) => {
		if (name == 'center') name = `${role.value}Center`
		if (name == 'storeup') name = `storeup?type=${menuJump}`
		if (name == 'exampaper' && menuJump == '12') name = 'exampaperlist'
		if (name == 'examrecord' && menuJump == '22') name = 'examfailrecord'
		let router = context?.$router
		name = '/' + name
		router.push(name)
	}
	init()
</script>

<style lang="scss" scoped>
	:deep(.menu_scrollbar) {
		height: 100%;

		:deep(.el-scrollbar__view) { height: 100%; }

		.menu_view {
			border: 0;
			padding: 8px 12px 110px;
			color: var(--app-text-main);
			background: transparent;
			height: 100%;

			.el-menu-item {
				padding: 0 14px;
				color: var(--app-text-regular);
				background: transparent;
				line-height: 42px;
				height: 42px;
				border-radius: var(--app-radius-pill);
				margin-bottom: 4px;
				transition: all 0.3s var(--app-bounce);
				font-weight: 500;
				.iconfont {
					margin: 0 10px 0 0;
					color: inherit;
					width: 24px;
					vertical-align: middle;
					font-size: 18px;
					text-align: center;
					transition: transform 0.3s var(--app-bounce);
				}
			}

			.el-menu-item:hover {
				color: var(--app-primary);
				background: var(--app-primary-light);
				transform: translateX(3px);
				.iconfont { transform: scale(1.15); }
			}

			.el-menu-item.is-active {
				color: #fff;
				background: var(--app-gradient);
				font-weight: 700;
				box-shadow: 0 4px 12px var(--app-primary-glow);
				.iconfont { transform: scale(1.1); }
			}

			.el-sub-menu {
				cursor: pointer;
				padding: 0;
				color: var(--app-text-regular);
				white-space: nowrap;
				background: none;
				position: relative;
				margin-bottom: 4px;

				.el-sub-menu__title {
					padding: 0 14px;
					color: var(--app-text-regular);
					background: transparent;
					line-height: 42px;
					height: 42px;
					border-radius: var(--app-radius-pill);
					transition: all 0.3s var(--app-bounce);
					font-weight: 500;
					.iconfont {
						margin: 0 10px 0 0;
						color: inherit;
						width: 24px;
						vertical-align: middle;
						font-size: 18px;
						text-align: center;
						transition: transform 0.3s var(--app-bounce);
					}
					.el-sub-menu__icon-arrow {
						margin: -3px 0 0 8px;
						color: inherit;
						vertical-align: middle;
						font-size: 12px;
						position: static;
					}
				}

				.el-sub-menu__title:hover {
					color: var(--app-primary);
					background: var(--app-primary-light);
					transform: translateX(3px);
					.iconfont { transform: scale(1.15); }
				}
			}

			.is-active {
				.el-sub-menu__title {
					color: var(--app-primary);
					font-weight: 700;
				}
			}

			.el-menu--inline {
				border: none;
				padding: 2px 0 2px 8px;
				background: transparent;

				.menu_item_view {
					padding: 0 14px 0 36px;
					color: var(--app-text-muted);
					background: transparent;
					line-height: 38px;
					height: 38px;
					border-radius: var(--app-radius-pill);
					margin: 0 0 3px;
					font-weight: 500;
					font-size: 13px;
					transition: all 0.3s var(--app-bounce);
				}

				.menu_item_view:hover {
					color: var(--app-primary);
					background: var(--app-primary-light);
					transform: translateX(3px);
				}

				.is-active.menu_item_view {
					color: #fff;
					background: var(--app-gradient);
					font-weight: 700;
					box-shadow: 0 3px 10px var(--app-primary-glow);
				}
			}
		}

		.el-menu--collapse {
			padding: 8px 8px 110px;
			color: var(--app-text-main);
			background: transparent;
			height: 100%;

			.el-menu-item,
			.el-sub-menu__title {
				padding: 0;
				justify-content: center;
				color: var(--app-text-regular);
				background: transparent;
				line-height: 42px;
				height: 42px;
				border-radius: var(--app-radius-pill);
				margin-bottom: 4px;
				transition: all 0.3s var(--app-bounce);
				.iconfont {
					margin: 0;
					color: inherit;
					width: 100%;
					vertical-align: middle;
					font-size: 20px;
					text-align: center;
					transition: transform 0.3s var(--app-bounce);
				}
			}

			.el-menu-item:hover,
			.el-sub-menu__title:hover {
				color: var(--app-primary);
				background: var(--app-primary-light);
				.iconfont { transform: scale(1.2); }
			}

			.el-menu-item.is-active,
			.is-active .el-sub-menu__title {
				color: #fff;
				background: var(--app-gradient);
				box-shadow: 0 4px 12px var(--app-primary-glow);
				.iconfont { transform: scale(1.1); }
			}
		}
	}
</style>
<style lang="scss">
	.el-popper{
		.el-menu--popup-container {
			.el-menu--popup{
				border: 2px solid var(--app-border);
				padding: 8px;
				background: var(--app-card-bg);
				border-radius: var(--app-radius);
				box-shadow: var(--app-shadow-lg);

				.menu_item_view {
					padding: 0 20px;
					color: var(--app-text-regular);
					background: transparent;
					line-height: 40px;
					height: 40px;
					border-radius: var(--app-radius-pill);
					font-weight: 500;
					transition: all 0.3s var(--app-bounce);
				}
				.menu_item_view:hover {
					color: var(--app-primary);
					background: var(--app-primary-light);
					transform: translateX(3px);
				}
				.is-active.menu_item_view {
					color: #fff;
					background: var(--app-gradient);
					font-weight: 700;
					box-shadow: 0 3px 10px var(--app-primary-glow);
				}
			}
		}
	}
</style>
