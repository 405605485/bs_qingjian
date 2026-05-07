<template>
	<div class="layout_shell" style="height: 100%;">
		<index-aside :collapse="collapse" :class="collapse?'index-aside-collapse':'index-aside'"></index-aside>
		<el-main class="main_view candy_transition" style="max-width:100%" :class="collapse?'main_view-collapse':''">
			<index-header class="index_header candy_transition" :collapse="collapse"
				@collapseChange="collapseChange" :style="{'width':'100%','max-width':'100%'}">
			</index-header>
			<index-tags class="index_tags" :style="{'width':'100%','max-width':'100%'}">
			</index-tags>
			<router-view class="router-view candy_transition"
				style="background: transparent;max-width:100%" v-slot="{Component}">
				<keep-alive>
					<transition name="candy-page" mode="out-in">
						<component :is="Component" />
					</transition>
				</keep-alive>
			</router-view>
		</el-main>
	</div>
</template>

<script setup>
	import IndexAside from '@/components/index/indexMenu'
	import IndexHeader from '@/components/index/indexTop'
	import IndexTags from '@/components/index/indexTags'
	import menu from "@/utils/menu"
	import router from '../../router'
	import { ref, getCurrentInstance } from 'vue'
	const context = getCurrentInstance()?.appContext.config.globalProperties
	const collapse = ref(false)
	const collapseChange = () => { collapse.value = !collapse.value }
	const menuList = ref([])
	const role = ref('')

	const fetchMenusFromApi = async () => {
		try {
			const res = await context?.$http({ url: 'menu/list', method: 'get', params: { page: 1, limit: 1, sort: 'id' } })
			const raw = res?.data?.data?.list?.[0]?.menujson || '[]'
			const parsed = JSON.parse(raw)
			if (Array.isArray(parsed) && parsed.length) {
				context?.$toolUtil.storageSet('menus', JSON.stringify(parsed))
				return parsed
			}
		} catch {}
		return null
	}

	const applyAndRegisterRoutes = (menus) => {
		if (!menus || !Array.isArray(menus) || !menus.length) return false
		role.value = context?.$toolUtil.storageGet('role')
		let backMenu = null
		for (let i = 0; i < menus.length; i++) {
			if (menus[i].roleName === role.value) {
				backMenu = menus[i].backMenu
				break
			}
		}
		if (!backMenu || !backMenu.length) return false
		menuList.value = backMenu
		const routeObj = makeMenu(backMenu)
		router.addRoute(routeObj)
		return true
	}

	const init = async () => {
		let menus = menu.list()
		if (!applyAndRegisterRoutes(menus)) {
			menus = await fetchMenusFromApi()
			if (!applyAndRegisterRoutes(menus)) {
				setTimeout(async () => {
					const retryMenus = await fetchMenusFromApi()
					applyAndRegisterRoutes(retryMenus)
				}, 600)
			}
		}
	}
	const makeMenu = (menuData) => {
		let brr = { path: '/1', component: () => import('../../views/index'), children: [] }
		if (!menuData) return brr
		for (let x in menuData) {
			if (!menuData[x].child) continue
			for (let i in menuData[x].child) {
				brr.children.push({
					path: '/' + menuData[x].child[i].tableName,
					name: menuData[x].child[i].menu,
					component: () => import(/* webpackChunkName: "list-[request]" */ `@/views/${menuData[x].child[i].tableName}/list.vue`)
				})
			}
		}
		return brr
	}
	init()
</script>
<style lang="scss" scoped>
	a:hover { background: transparent; }

	.layout_shell { position: relative; min-height: 100vh; }

	.el-main {
		padding: 0;
		margin: 0 0 0 250px;
		overflow: hidden;
		background: var(--app-bg-gradient);
		min-height: 100vh;
	}
	.main_view-collapse { padding: 0; margin: 0 0 0 80px; }
	.main_view { position: relative; padding: 0; }

	.index-aside {
		padding: 80px 0 24px;
		z-index: 9;
		overflow: hidden;
		top: 0; left: 0;
		background: var(--app-card-bg);
		width: 250px;
		border-right: 2px solid var(--app-border);
		position: fixed;
		height: 100%;
		box-shadow: 4px 0 20px rgba(37, 99, 235, 0.06);
	}
	.index-aside-collapse {
		box-shadow: 4px 0 20px rgba(37, 99, 235, 0.06);
		overflow: hidden;
		top: 0; left: 0;
		background: var(--app-card-bg);
		width: 80px;
		position: fixed;
		height: 100%;
		padding-top: 80px;
		border-right: 2px solid var(--app-border);
	}

	.index_header { width: 100%; z-index: 999; }
	.index_tags { width: 100%; z-index: 999; }

	.candy_transition {
		transition: margin 0.35s var(--app-bounce), width 0.35s var(--app-bounce), transform 0.35s var(--app-bounce);
	}

	/* Page transition inside keep-alive */
	.candy-page-enter-active {
		transition: opacity 0.3s var(--app-ease), transform 0.35s var(--app-bounce);
	}
	.candy-page-leave-active {
		transition: opacity 0.15s var(--app-ease), transform 0.15s var(--app-ease);
	}
	.candy-page-enter-from {
		opacity: 0;
		transform: translateY(20px) scale(0.98);
	}
	.candy-page-leave-to {
		opacity: 0;
		transform: translateY(-10px) scale(0.99);
	}

	@media (max-width: 768px) {
		.el-main { margin-left: 0; padding-top: 0; }
		.main_view-collapse { margin-left: 0; }
		.index-aside, .index-aside-collapse {
			transform: translateX(-100%);
			width: 0; padding: 0;
			border-right: none; box-shadow: none;
		}
	}
</style>
