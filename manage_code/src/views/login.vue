<template>
	<div class="gov-auth-page">
		<div class="auth-shell">
			<section class="auth-aside">
				<div class="brand-row">
					<div class="brand-mark">SG</div>
					<div class="brand-text">
						<div class="brand-title">校园二手交易平台</div>
						<div class="brand-sub">校园闲置交易与后台管理系统</div>
					</div>
				</div>

				<h1 class="hero-title">连接校园闲置<br>让交易更简单</h1>
				<p class="hero-desc">聚合商品发布、浏览、下单与管理能力，面向用户、商家和管理员提供统一入口。</p>

				<div class="scene-grid">
					<div class="scene-card scene-card-large">闲置发布</div>
					<div class="scene-card">在线沟通</div>
					<div class="scene-card">订单管理</div>
				</div>

				<div class="stats-row">
					<div class="stat-item">
						<div class="stat-num">10万+</div>
						<div class="stat-label">平台访问量</div>
					</div>
					<div class="stat-item">
						<div class="stat-num">99%</div>
						<div class="stat-label">交易满意度</div>
					</div>
					<div class="stat-item">
						<div class="stat-num">365天</div>
						<div class="stat-label">稳定在线服务</div>
					</div>
				</div>
			</section>

			<section class="auth-panel">
				<div class="panel-card">
					<h2 class="panel-title">用户登录</h2>
					<p class="panel-subtitle">欢迎使用校园二手交易平台</p>

					<div class="role-title" v-if="userList.length">快速登录</div>
					<div class="role-grid" v-if="userList.length">
						<button
							v-for="(item, idx) in userList"
							:key="`${item.tableName}-${item.roleName}`"
							type="button"
							class="role-card"
							:class="[{ active: loginForm.role === item.roleName }, roleClass(idx)]"
							@click="loginForm.role = item.roleName"
						>
							<div class="role-icon">{{ roleShort(item.roleName) }}</div>
							<div class="role-name">{{ item.roleName }}</div>
						</button>
					</div>

					<el-form :model="loginForm" class="panel-form" @submit.prevent="handleLogin">
						<div class="input-group">
							<input
								v-model="loginForm.username"
								class="auth-input"
								placeholder="请输入账号"
								@keyup.enter="handleLogin"
							/>
						</div>

						<div class="input-group">
							<input
								v-model="loginForm.password"
								class="auth-input"
								type="password"
								placeholder="请输入密码"
								@keyup.enter="handleLogin"
							/>
						</div>

						<div class="form-meta">
							<span>记住密码</span>
							<span class="meta-link">忘记密码？</span>
						</div>

						<button
							type="button"
							class="primary-btn"
							:disabled="loading"
							@click="handleLogin"
						>
							<span v-if="loading" class="spinner"></span>
							<span v-else>登 录</span>
						</button>

						<button type="button" class="ghost-btn" @click="goRegister">还没有账号？立即注册</button>
					</el-form>
				</div>
			</section>
		</div>
	</div>
</template>

<script setup>
	import { getCurrentInstance, onMounted, ref } from 'vue'
	import { useRouter } from 'vue-router'

	const context = getCurrentInstance()?.appContext.config.globalProperties
	const router = useRouter()
	const menus = ref([])
	const userList = ref([])
	const loading = ref(false)
	const loginForm = ref({ role: '', username: '', password: '' })

	const DEFAULT_ROLE_OPTIONS = [
		{ roleName: '管理员', tableName: 'users', hasBackLogin: true },
		{ roleName: '用户', tableName: 'yonghu', hasBackLogin: true },
		{ roleName: '商家', tableName: 'shangjia', hasBackLogin: true }
	]

	const roleClass = (idx) => {
		if (idx % 3 === 1) return 'role-gold'
		if (idx % 3 === 2) return 'role-gray'
		return 'role-blue'
	}

	const roleShort = (roleName = '') => String(roleName || '').slice(0, 1) || '角'

	const getLoginRoleOptions = (menuItems = []) => {
		return menuItems.filter((item) => {
			const marker = String(item?.hasBackLogin ?? '').toLowerCase()
			return item?.hasBackLogin === true || marker === 'true' || marker === '1' || marker === 'yes' || marker.includes('是')
		})
	}

	const getSelectedRole = () => {
		if (userList.value.length <= 1) return userList.value[0] || null
		return userList.value.find((item) => item.roleName === loginForm.value.role) || null
	}

	const isDisabledAccount = (user) => {
		const status = String(user?.status ?? user?.zhuangtai ?? '').trim().toLowerCase()
		return status === 'disabled' || status === 'forbidden' || status === '禁用'
	}

	const getRejectMsg = (err) => {
		if (!err) return ''
		if (typeof err === 'string') return err
		return err?.data?.msg || err?.response?.data?.msg || err?.message || ''
	}

const LOGIN_ERROR_MSG_MAP = {
	管理员: '管理员账号或密码错误，请重新输入',
	用户: '用户账号或密码错误，请重新输入',
	商家: '商家账号或密码错误，请重新输入'
}

const resolveRoleLoginErrorMsg = (roleName, rawMsg = '') => {
	const msg = String(rawMsg || '').trim()
	if (!msg || msg.includes('[object Object]') || /\?{3,}/.test(msg)) {
		return LOGIN_ERROR_MSG_MAP[roleName] || '账号或密码错误，请重新输入'
	}
	if (/禁用|冻结|锁定/.test(msg)) return msg
	if (/网络|超时|timeout|Network Error/i.test(msg)) return '网络异常，请稍后重试'
	return LOGIN_ERROR_MSG_MAP[roleName] || '账号或密码错误，请重新输入'
}

	const goRegister = () => { router.push('/register') }

	const loadMenus = async () => {
		try {
			const res = await context?.$http({
				url: 'menu/list',
				method: 'get',
				params: { page: 1, limit: 1, sort: 'id' }
			})
			const rawMenuJson = res?.data?.data?.list?.[0]?.menujson || '[]'
			const parsedMenus = JSON.parse(rawMenuJson)
			menus.value = Array.isArray(parsedMenus) ? parsedMenus : []
			if (menus.value.length) context?.$toolUtil.storageSet('menus', JSON.stringify(menus.value))
			userList.value = getLoginRoleOptions(menus.value)
		} catch {
			userList.value = []
		}

		if (!userList.value.length) userList.value = DEFAULT_ROLE_OPTIONS
		if (!loginForm.value.role && userList.value.length) loginForm.value.role = userList.value[0].roleName
	}

	const forceLoadMenus = async () => {
		try {
			const res = await context?.$http({
				url: 'menu/list',
				method: 'get',
				params: { page: 1, limit: 1, sort: 'id' }
			})
			const rawMenuJson = res?.data?.data?.list?.[0]?.menujson || '[]'
			const parsedMenus = JSON.parse(rawMenuJson)
			if (Array.isArray(parsedMenus) && parsedMenus.length) {
				menus.value = parsedMenus
				context?.$toolUtil.storageSet('menus', JSON.stringify(parsedMenus))
			}
		} catch {}
	}

	const handleLogin = async () => {
		loginForm.value.username = context?.$toolUtil.sanitizeText(loginForm.value.username)
		loginForm.value.password = context?.$toolUtil.sanitizeText(loginForm.value.password)

		if (!loginForm.value.username) { context?.$toolUtil.message('请输入账号', 'error'); return }
		if (!loginForm.value.password) { context?.$toolUtil.message('请输入密码', 'error'); return }

		const selectedRole = getSelectedRole()
		if (!selectedRole) { context?.$toolUtil.message('请选择有效的角色', 'error'); return }

		loading.value = true
		try {
			const loginRes = await context?.$http({
				url: `${selectedRole.tableName}/login`,
				method: 'post',
				params: { username: loginForm.value.username, password: loginForm.value.password }
			})
			const payload = loginRes?.data || {}
			context?.$toolUtil.storageSet('Token', payload.token)
			if (payload.refreshToken) context?.$toolUtil.storageSet('RefreshToken', payload.refreshToken)
			context?.$toolUtil.storageSet('role', selectedRole.roleName)
			context?.$toolUtil.storageSet('sessionTable', selectedRole.tableName)
			context?.$toolUtil.storageSet('adminName', payload.username || loginForm.value.username)

			await forceLoadMenus()

			const sessionRes = await context?.$http({ url: `${selectedRole.tableName}/session`, method: 'get' })
			const user = sessionRes?.data?.data || {}
			if (isDisabledAccount(user)) {
				context?.$toolUtil.storageClear()
				context?.$toolUtil.message('该账号已被禁用', 'error')
				return
			}
			router.push('/')
		} catch (err) {
			const msg = getRejectMsg(err)
			// 登录失败统一使用角色化文案，避免后端乱码提示直接展示
			if (String(err?.config?.url || '').includes('/login')) {
				context?.$toolUtil.message(resolveRoleLoginErrorMsg(selectedRole.roleName, msg), 'error')
				return
			}
			if (msg && !String(msg).includes('[object Object]')) context?.$toolUtil.message(msg, 'error')
		} finally {
			loading.value = false
		}
	}

	onMounted(() => { loadMenus() })
</script>

<style lang="scss" scoped>
	.gov-auth-page {
		min-height: 100vh;
		padding: 28px;
		background: var(--app-bg-gradient);
	}

	.auth-shell {
		max-width: 1240px;
		margin: 0 auto;
		display: grid;
		grid-template-columns: 1fr 420px;
		gap: 42px;
		align-items: center;
		min-height: calc(100vh - 56px);
	}

	.auth-aside {
		padding: 18px 8px;
	}

	.brand-row {
		display: flex;
		align-items: center;
		gap: 12px;
		margin-bottom: 36px;
	}

	.brand-mark {
		width: 40px;
		height: 40px;
		border-radius: 10px;
		display: flex;
		align-items: center;
		justify-content: center;
		font-weight: 800;
		font-size: 14px;
		color: var(--app-primary);
		background: #fff;
		border: 1px solid var(--app-border);
		box-shadow: var(--app-shadow-sm);
	}

	.brand-title {
		font-size: 34px;
		line-height: 1;
		font-weight: 800;
		color: var(--app-text-main);
	}

	.brand-sub {
		margin-top: 6px;
		font-size: 13px;
		color: var(--app-text-muted);
	}

	.hero-title {
		margin: 0;
		font-size: clamp(34px, 4vw, 54px);
		line-height: 1.2;
		font-weight: 800;
		letter-spacing: 1px;
		color: var(--app-text-main);
	}

	.hero-desc {
		margin: 16px 0 28px;
		font-size: 16px;
		line-height: 1.8;
		color: var(--app-text-muted);
		max-width: 560px;
	}

	.scene-grid {
		display: grid;
		grid-template-columns: 1.2fr 1fr;
		gap: 12px;
		max-width: 560px;
	}

	.scene-card {
		height: 116px;
		border-radius: 14px;
		border: 1px solid var(--app-border);
		background: #fff;
		display: flex;
		align-items: center;
		justify-content: center;
		color: var(--app-text-regular);
		font-weight: 700;
		box-shadow: var(--app-shadow-sm);
	}

	.scene-card-large {
		grid-row: span 2;
		height: 244px;
		background: linear-gradient(160deg, #ffffff 0%, var(--app-accent-light) 100%);
	}

	.stats-row {
		display: flex;
		gap: 22px;
		margin-top: 28px;
	}

	.stat-item { min-width: 110px; }

	.stat-num {
		font-size: 34px;
		font-weight: 800;
		line-height: 1.1;
		color: var(--app-text-main);
	}

	.stat-label {
		margin-top: 6px;
		font-size: 13px;
		color: var(--app-text-muted);
	}

	.auth-panel {
		display: flex;
		justify-content: center;
	}

	.panel-card {
		width: 100%;
		background: var(--app-card-bg);
		border: 1px solid var(--app-border);
		border-radius: 18px;
		padding: 30px 28px;
		box-shadow: var(--app-shadow-lg);
	}

	.panel-title {
		margin: 0;
		text-align: center;
		font-size: 32px;
		font-weight: 800;
		color: var(--app-text-main);
	}

	.panel-subtitle {
		margin: 8px 0 22px;
		text-align: center;
		font-size: 14px;
		color: var(--app-text-muted);
	}

	.role-title {
		font-size: 13px;
		font-weight: 700;
		color: var(--app-text-muted);
		margin-bottom: 10px;
	}

	.role-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 10px;
		margin-bottom: 16px;
	}

	.role-card {
		border: 1px solid var(--app-border);
		background: #f8f9fc;
		border-radius: 12px;
		padding: 10px 6px;
		cursor: pointer;
		transition: var(--app-transition-soft);
	}

	.role-card:hover { border-color: var(--app-primary); transform: translateY(-1px); }

	.role-card.active {
		border-color: var(--app-primary);
		box-shadow: 0 0 0 3px var(--app-primary-glow);
		background: #fff;
	}

	.role-icon {
		width: 34px;
		height: 34px;
		margin: 0 auto 8px;
		border-radius: 10px;
		display: flex;
		align-items: center;
		justify-content: center;
		font-weight: 700;
		font-size: 14px;
	}

	.role-name {
		font-size: 12px;
		font-weight: 700;
		color: var(--app-text-regular);
		line-height: 1.2;
	}

	.role-blue .role-icon { color: #fff; background: var(--app-primary); }
	.role-gold .role-icon { color: #5f4a1f; background: #d8be72; }
	.role-gray .role-icon { color: #fff; background: #8a94a6; }

	.panel-form {
		display: flex;
		flex-direction: column;
		gap: 12px;
	}

	.input-group {
		border: 1px solid var(--app-border);
		background: #f8f9fc;
		border-radius: 12px;
		padding: 0 14px;
		transition: var(--app-transition-soft);
	}

	.input-group:focus-within {
		border-color: var(--app-primary);
		background: #fff;
		box-shadow: 0 0 0 3px var(--app-primary-glow);
	}

	.auth-input {
		width: 100%;
		height: 46px;
		border: none;
		outline: none;
		background: transparent;
		font-size: 15px;
		color: var(--app-text-main);
	}

	.auth-input::placeholder { color: #98a2b3; }

	.form-meta {
		display: flex;
		justify-content: space-between;
		font-size: 13px;
		color: var(--app-text-muted);
		margin: 2px 2px 4px;
	}

	.meta-link { cursor: pointer; }

	.primary-btn,
	.ghost-btn {
		height: 46px;
		border-radius: 12px;
		font-size: 15px;
		font-weight: 700;
		cursor: pointer;
		transition: var(--app-transition-soft);
	}

	.primary-btn {
		border: none;
		color: #fff;
		background: var(--app-gradient);
		box-shadow: 0 8px 18px rgba(47, 70, 115, 0.25);
	}

	.primary-btn:hover {
		transform: translateY(-1px);
		box-shadow: 0 10px 22px rgba(47, 70, 115, 0.3);
	}

	.primary-btn:disabled {
		opacity: 0.65;
		cursor: not-allowed;
	}

	.ghost-btn {
		border: 1px solid var(--app-border);
		background: #fff;
		color: var(--app-text-regular);
	}

	.ghost-btn:hover {
		border-color: var(--app-primary);
		color: var(--app-primary);
	}

	.spinner {
		width: 18px;
		height: 18px;
		margin: 0 auto;
		border-radius: 50%;
		border: 3px solid rgba(255, 255, 255, 0.3);
		border-top-color: #fff;
		display: inline-block;
		animation: spin 0.8s linear infinite;
	}

	@keyframes spin { to { transform: rotate(360deg); } }

	@media (max-width: 1100px) {
		.auth-shell {
			grid-template-columns: 1fr;
			gap: 20px;
		}

		.auth-aside {
			padding: 4px 2px;
		}

		.scene-grid,
		.hero-desc { max-width: 100%; }
	}

	@media (max-width: 768px) {
		.gov-auth-page { padding: 14px; }
		.panel-card { padding: 22px 16px; }
		.panel-title { font-size: 28px; }
		.role-grid { grid-template-columns: 1fr; }
		.scene-grid { grid-template-columns: 1fr; }
		.scene-card, .scene-card-large { height: 112px; grid-row: auto; }
		.stats-row { gap: 14px; flex-wrap: wrap; }
	}
</style>
