<template>
	<div>
		<div class="app-contain">
			<div class="page_form_header candy-header">
				<div class="page_form_badge">🔐 安全设置</div>
				<h2 class="page_form_title">修改密码</h2>
				<p class="page_form_desc">修改当前账号的登录密码，修改成功后需要使用新密码重新登录。</p>
			</div>
			<el-form ref="passwordFormRef" class="candy-form-card" :model="form" label-width="140px" :rules="rules">
				<el-form-item label="当前密码" prop="currentPassword">
					<el-input v-model="form.currentPassword" class="list_inp" type="password" show-password />
				</el-form-item>
				<el-form-item label="新密码" prop="newPassword">
					<el-input v-model="form.newPassword" class="list_inp" type="password" show-password />
				</el-form-item>
				<el-form-item label="确认新密码" prop="confirmPassword">
					<el-input v-model="form.confirmPassword" class="list_inp" type="password" show-password />
				</el-form-item>
				<span class="form-btn-box">
					<button type="button" class="candy-submit-btn" :disabled="loading" @click="onSubmit">
						<span v-if="loading" class="spinner"></span>
						<span v-else>💾 保存修改</span>
					</button>
				</span>
			</el-form>
		</div>
	</div>
</template>

<script setup>
	import { getCurrentInstance, reactive, ref } from 'vue'
	import { useRouter } from 'vue-router'

	const context = getCurrentInstance()?.appContext.config.globalProperties
	const router = useRouter()
	const loading = ref(false)
	const passwordFormRef = ref(null)
	const form = reactive({ currentPassword: '', newPassword: '', confirmPassword: '' })

	const rules = {
		currentPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
		newPassword: [
			{ required: true, message: '请输入新密码', trigger: 'blur' },
			{ min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
		],
		confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }]
	}

	const resetForm = () => { form.currentPassword = ''; form.newPassword = ''; form.confirmPassword = '' }

	const onSubmit = async () => {
		if (!passwordFormRef.value) return
		try {
			await passwordFormRef.value.validate()
			if (form.newPassword !== form.confirmPassword) {
				context?.$toolUtil.message('两次输入的密码不一致', 'error'); return
			}
			loading.value = true
			await context?.$http({ url: 'auth/password', method: 'post', data: { currentPassword: form.currentPassword, newPassword: form.newPassword } })
			await context?.$http({ url: 'auth/logout', method: 'post' }).catch(() => {})
			context?.$toolUtil.message('密码修改成功，请重新登录', 'success')
			context?.$toolUtil.storageClear()
			resetForm()
			router.replace('/login')
		} catch (error) { return error }
		finally { loading.value = false }
	}
</script>

<style lang="scss" scoped>
	.candy-header .page_form_badge {
		background: var(--app-gradient-soft);
		color: #1d4ed8;
	}
	.candy-header .page_form_title { color: var(--app-text-main); }
	.candy-header .page_form_desc { color: var(--app-text-muted); }

	.candy-form-card {
		border: 2px solid var(--app-border);
		border-radius: var(--app-radius-lg);
		padding: 28px 24px;
		margin: 0;
		background: var(--app-card-bg);
		box-shadow: var(--app-shadow);

		:deep(.el-form-item) {
			margin: 0 0 20px;
			.el-form-item__label { color: var(--app-text-main); font-weight: 600; }
			.el-form-item__content {
				display: flex; width: calc(100% - 140px);
				.list_inp { width: min(100%, 520px); }
			}
		}

		.form-btn-box {
			display: flex; width: 100%; justify-content: center; padding-top: 6px;
		}
	}

	.candy-submit-btn {
		border: none; cursor: pointer;
		border-radius: var(--app-radius-sm);
		padding: 0 32px; margin: 0; outline: none;
		color: #fff; background: var(--app-gradient);
		font-size: 15px; font-weight: 700;
		min-width: 140px; height: 44px;
		box-shadow: 0 6px 20px var(--app-primary-glow);
		transition: var(--app-transition);
		display: flex; align-items: center; justify-content: center; gap: 6px;
	}
	.candy-submit-btn:hover {
		transform: translateY(-2px) scale(1.02);
		box-shadow: 0 10px 28px var(--app-primary-glow), var(--app-shadow-glow);
	}
	.candy-submit-btn:active { transform: scale(0.96); }
	.candy-submit-btn:disabled { opacity: 0.65; pointer-events: none; }

	.spinner {
		width: 18px; height: 18px;
		border: 2px solid rgba(255,255,255,0.3);
		border-top-color: #fff; border-radius: 50%;
		animation: spin 0.6s linear infinite;
	}
	@keyframes spin { to { transform: rotate(360deg); } }

	@media (max-width: 768px) {
		.candy-form-card {
			padding: 18px 14px; border-radius: var(--app-radius);
			:deep(.el-form-item .el-form-item__content) { width: 100%; }
			:deep(.list_inp) { width: 100% !important; }
			.form-btn-box .candy-submit-btn { width: 100%; }
		}
	}
</style>
