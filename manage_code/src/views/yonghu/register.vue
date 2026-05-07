<template>
	<div class="gov-auth-page">
		<div class="auth-shell auth-shell-register">
			<section class="auth-aside">
				<div class="brand-row">
					<div class="brand-mark">SG</div>
					<div class="brand-text">
						<div class="brand-title">校园二手交易平台</div>
						<div class="brand-sub">校园闲置交易与后台管理系统</div>
					</div>
				</div>

				<h1 class="hero-title">统一身份注册<br>安全便捷接入</h1>
				<p class="hero-desc">为用户、商家和管理员提供规范化注册入口，确保账号信息可追溯、可管理。</p>

				<div class="aside-list">
					<div class="aside-item">实名认证信息校验</div>
					<div class="aside-item">手机号规则校验</div>
					<div class="aside-item">校园邮箱专属验证</div>
				</div>
			</section>

			<section class="auth-panel">
				<div class="panel-card">
					<h2 class="panel-title">用户注册</h2>
					<p class="panel-subtitle">创建账号后即可登录 {{ projectName }}</p>

					<el-form :model="registerForm" class="panel-form" @submit.prevent>
						<div class="form-row form-row-single">
							<div class="input-group">
								<el-select class="auth-select" v-model="tableName" placeholder="请选择注册角色" @change="handleRoleChange">
									<el-option v-for="item in roleList" :key="item.tableName" :label="item.roleName" :value="item.tableName" />
								</el-select>
							</div>
						</div>

						<div class="form-row">
							<div class="input-group">
								<input class="auth-input" v-model="registerForm.zhanghao" placeholder="请输入账号" />
							</div>
							<div class="input-group">
								<input class="auth-input" v-model="registerForm.mima" placeholder="请输入密码" type="password" />
							</div>
						</div>

						<div class="form-row">
							<div class="input-group">
								<input class="auth-input" v-model="registerForm.mima2" placeholder="请输入确认密码" type="password" />
							</div>
							<div class="input-group" v-if="tableName !== 'users'">
								<el-select class="auth-select" v-model="registerForm.xingbie" placeholder="请选择性别">
									<el-option v-for="item in yonghuxingbieLists" :key="item" :label="item" :value="item" />
								</el-select>
							</div>
						</div>

						<div class="form-row" v-if="tableName !== 'users'">
							<div class="input-group">
								<input class="auth-input" v-model="registerForm.shouji" placeholder="请输入手机号" />
							</div>
							<div class="input-group" v-if="tableName === 'yonghu'">
								<input class="auth-input" v-model="registerForm.email" placeholder="请输入 @zut.edu.cn 校园邮箱" />
							</div>
						</div>

						<div class="upload-wrap" v-if="tableName !== 'users'">
							<div class="upload-title">头像上传</div>
							<uploads
								action="file/upload"
								tip="请上传头像"
								:limit="3"
								:fileUrls="registerForm.touxiang ? registerForm.touxiang : ''"
								@change="touxiangUploadSuccess"
							/>
						</div>

						<button type="button" class="primary-btn" @click="handleRegister">注 册</button>
						<button type="button" class="ghost-btn" @click="close">已有账号？返回登录</button>
					</el-form>
				</div>
			</section>
		</div>
	</div>
</template>

<script setup>
	import { ref, getCurrentInstance } from 'vue'
	const context = getCurrentInstance()?.appContext.config.globalProperties
	const projectName = context?.$project.projectName

	const tableName = ref('yonghu')
	const roleList = ref([
		{ roleName: '用户', tableName: 'yonghu' },
		{ roleName: '商家', tableName: 'shangjia' },
		{ roleName: '管理员', tableName: 'users' }
	])
	const campusEmailSuffixes = ['@zut.edu.cn']

	const registerForm = ref({
		xingbie: '', zhanghao: '', mima: '', mima2: '', shouji: '', email: '', touxiang: ''
	})
	const yonghuxingbieLists = ref([])
	const init = () => { yonghuxingbieLists.value = '男,女'.split(',') }

	const isCampusEmail = (email) => {
		if (!email) return false
		return campusEmailSuffixes.some((s) => email.trim().toLowerCase().endsWith(s))
	}

	const handleRoleChange = () => {
		registerForm.value = { xingbie: '', zhanghao: '', mima: '', mima2: '', shouji: '', email: '', touxiang: '' }
	}

	const touxiangUploadSuccess = (fileUrls) => { registerForm.value.touxiang = fileUrls }

	const handleRegister = () => {
		const url = tableName.value + '/register'
		registerForm.value = context?.$toolUtil.sanitizeObject(registerForm.value, ['zhanghao', 'mima', 'mima2', 'xingbie', 'shouji', 'email'])
		if (registerForm.value.mima !== registerForm.value.mima2) {
			context?.$toolUtil.message('两次密码输入不一致', 'error'); return false
		}
		if (tableName.value !== 'users' && registerForm.value.shouji && !context?.$toolUtil.isMobile(registerForm.value.shouji)) {
			context?.$toolUtil.message('手机号格式不正确', 'error'); return false
		}
		if (tableName.value === 'yonghu') {
			if (!registerForm.value.email) { context?.$toolUtil.message('请输入校园邮箱', 'error'); return false }
			if (!context?.$toolUtil.isEmail(registerForm.value.email)) { context?.$toolUtil.message('邮箱格式不正确', 'error'); return false }
			if (!isCampusEmail(registerForm.value.email)) { context?.$toolUtil.message('仅支持 @zut.edu.cn 邮箱注册', 'error'); return false }
		}
		if (registerForm.value.touxiang != null) {
			registerForm.value.touxiang = registerForm.value.touxiang.replace(new RegExp(context?.$config.url, 'g'), '')
		}
		const submitData = { ...registerForm.value }
		if (tableName.value === 'users') {
			submitData.username = submitData.zhanghao
			submitData.password = submitData.mima
		}
		context?.$http({ url: `${url}`, method: 'post', data: submitData }).then(() => {
			context?.$toolUtil.message('注册成功', 'success', () => { context?.$router.push({ path: '/login' }) })
		})
	}

	const close = () => { context?.$router.push({ path: '/login' }) }
	init()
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
		grid-template-columns: 1fr 500px;
		gap: 38px;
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
		font-size: clamp(32px, 3.8vw, 52px);
		line-height: 1.2;
		font-weight: 800;
		letter-spacing: 1px;
		color: var(--app-text-main);
	}

	.hero-desc {
		margin: 16px 0 20px;
		font-size: 16px;
		line-height: 1.8;
		color: var(--app-text-muted);
		max-width: 560px;
	}

	.aside-list {
		display: grid;
		grid-template-columns: 1fr;
		gap: 10px;
		max-width: 560px;
	}

	.aside-item {
		padding: 14px 16px;
		border-radius: 12px;
		border: 1px solid var(--app-border);
		background: #fff;
		font-size: 14px;
		font-weight: 600;
		color: var(--app-text-regular);
		box-shadow: var(--app-shadow-sm);
	}

	.auth-panel { display: flex; justify-content: center; }

	.panel-card {
		width: 100%;
		background: var(--app-card-bg);
		border: 1px solid var(--app-border);
		border-radius: 18px;
		padding: 28px 24px;
		box-shadow: var(--app-shadow-lg);
	}

	.panel-title {
		margin: 0;
		text-align: center;
		font-size: 30px;
		font-weight: 800;
		color: var(--app-text-main);
	}

	.panel-subtitle {
		margin: 8px 0 20px;
		text-align: center;
		font-size: 14px;
		color: var(--app-text-muted);
	}

	.panel-form {
		display: flex;
		flex-direction: column;
		gap: 12px;
	}

	.form-row {
		display: grid;
		grid-template-columns: 1fr 1fr;
		gap: 12px;
	}

	.form-row-single { grid-template-columns: 1fr; }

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
		height: 44px;
		border: none;
		outline: none;
		background: transparent;
		font-size: 14px;
		color: var(--app-text-main);
	}

	.auth-input::placeholder { color: #98a2b3; }

	:deep(.auth-select) { width: 100%; }
	:deep(.auth-select .el-input__wrapper),
	:deep(.auth-select .el-select__wrapper) {
		background: transparent !important;
		box-shadow: none !important;
		padding: 0 !important;
		min-height: 44px;
	}

	.upload-wrap {
		border: 1px dashed var(--app-border);
		background: #f8f9fc;
		border-radius: 12px;
		padding: 12px;
	}

	.upload-title {
		font-size: 13px;
		font-weight: 700;
		color: var(--app-text-regular);
		margin-bottom: 8px;
	}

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

	.ghost-btn {
		border: 1px solid var(--app-border);
		background: #fff;
		color: var(--app-text-regular);
	}

	.ghost-btn:hover {
		border-color: var(--app-primary);
		color: var(--app-primary);
	}

	@media (max-width: 1100px) {
		.auth-shell {
			grid-template-columns: 1fr;
			gap: 20px;
		}
	}

	@media (max-width: 768px) {
		.gov-auth-page { padding: 14px; }
		.panel-card { padding: 20px 14px; }
		.panel-title { font-size: 26px; }
		.form-row { grid-template-columns: 1fr; }
	}
</style>
