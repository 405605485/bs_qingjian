<template>
	<div>
		<div class="app-contain">
			<div class="page_form_header candy-header">
				<div class="page_form_badge">🧑‍🎓 个人中心</div>
				<h2 class="page_form_title">个人中心</h2>
				<p class="page_form_desc">维护当前登录用户的基础信息与头像资料。</p>
				<div class="campus_tag_row">
					<el-tag type="success" v-if="isCampusVerified">🎓 校园认证用户</el-tag>
					<el-tag type="warning" v-else>未完成校园认证</el-tag>
					<el-tag type="info" v-if="creditLabel" class="credit_tag">{{ creditLabel }}</el-tag>
				</div>
				<div v-if="user.email" class="profile_meta">📧 校园邮箱：{{ user.email }}</div>
				<div class="quick_action_row">
					<button class="quick-btn" @click="goMyPublish">📦 我发布的商品</button>
					<button class="quick-btn" @click="goMyOrders">📋 我的订单</button>
					<button class="quick-btn" @click="goMyStoreup">💖 我的收藏</button>
					<button class="quick-btn quick-btn-danger" @click="goMyReports">🚨 我的举报</button>
				</div>
			</div>
			<el-form class="candy-form-card" ref="userinfoFormRef" :model="form" label-width="100px">
				<el-row>
					<el-col :span="24">
						<el-form-item label="账号" prop="zhanghao">
							<el-input class="list_inp" v-model="user.zhanghao" readonly placeholder="账号" clearable />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="性别" prop="xingbie">
							<el-select class="list_sel" v-model="user.xingbie" placeholder="请选择性别">
								<el-option v-for="item in yonghuxingbieLists" :key="item" :label="item" :value="item" />
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="手机" prop="shouji">
							<el-input class="list_inp" v-model="user.shouji" placeholder="手机" clearable />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="头像" prop="touxiang">
							<uploads
								action="file/upload" tip="请上传头像" :limit="3"
								style="width: 100%; text-align: left;"
								:fileUrls="user.touxiang ? user.touxiang : ''"
								@change="yonghutouxiangUploadSuccess"
							/>
						</el-form-item>
					</el-col>
					<span class="form-btn-box">
						<button type="button" class="candy-submit-btn" @click="onSubmit">💾 保存</button>
					</span>
				</el-row>
			</el-form>
		</div>
	</div>
</template>

<script setup>
import { ref, getCurrentInstance } from 'vue'
const context = getCurrentInstance()?.appContext.config.globalProperties
const tableName = ref('yonghu')
const user = ref({})
const yonghuxingbieLists = ref([])
const currentUserName = ref('')
const isCampusVerified = ref(false)
const creditLabel = ref('')
const init = () => { yonghuxingbieLists.value = '男,女'.split(',') }
const yonghutouxiangUploadSuccess = (fileUrls) => { user.value.touxiang = fileUrls }
const onSubmit = () => {
	if (user.value.shouji && !context?.$toolUtil.isMobile(user.value.shouji)) {
		context?.$toolUtil.message('手机应输入手机格式', 'error'); return false
	}
	if (user.value.touxiang != null) {
		user.value.touxiang = user.value.touxiang.replace(new RegExp(context?.$config.url, 'g'), '')
	}
	if (user.value.money && !context?.$toolUtil.isNumber(user.value.money)) {
		context?.$toolUtil.message('余额应输入数字', 'error'); return false
	}
	context?.$http({ url: `${tableName.value}/update`, method: 'post', data: user.value }).then(() => {
		context?.$toolUtil.message('修改成功', 'success')
	})
}
const goMyPublish = () => { context?.$router.push(`/shangpinxinxi?mine=1&owner=${encodeURIComponent(currentUserName.value || user.value.zhanghao || '')}`) }
const goMyOrders = () => { context?.$router.push('/orders') }
const goMyStoreup = () => { context?.$router.push('/storeup') }
const goMyReports = () => { context?.$router.push('/userReport') }
const getInfo = () => {
	currentUserName.value = context?.$toolUtil.storageGet('adminName')
	context?.$http({ url: `${tableName.value}/session`, method: 'get' }).then((res) => {
		user.value = res.data.data
		const campusFlag = user.value.isCampusVerified ?? user.value.campusVerified ?? user.value.campus_verified
		isCampusVerified.value = campusFlag === 1 || campusFlag === '1' || campusFlag === true
		const score = user.value.creditScore ?? user.value.credit_score
		const level = user.value.creditLevel ?? user.value.credit_level
		creditLabel.value = score != null && score !== '' ? `信用分 ${score}` + (level ? ` · ${level}` : '') : ''
		init()
	})
}
getInfo()
</script>

<style lang="scss" scoped>
	.candy-header .page_form_badge {
		background: var(--app-gradient-soft); color: #1d4ed8;
	}
	.candy-header .page_form_title { color: var(--app-text-main); }
	.candy-header .page_form_desc { color: var(--app-text-muted); }

	.campus_tag_row { margin-top: 12px; display: flex; gap: 8px; flex-wrap: wrap; }
	.credit_tag { margin-left: 0; }
	.profile_meta { margin-top: 10px; color: var(--app-text-regular); font-size: 14px; }

	.quick_action_row {
		display: flex; gap: 10px; flex-wrap: wrap; margin-top: 16px;
	}
	.quick-btn {
		padding: 8px 18px; border-radius: var(--app-radius-sm);
		border: 2px solid var(--app-border); background: var(--app-card-bg);
		color: var(--app-text-main); font-size: 13px; font-weight: 600;
		cursor: pointer; transition: var(--app-transition);
	}
	.quick-btn:hover {
		border-color: var(--app-primary); color: var(--app-primary);
		background: var(--app-primary-light);
		transform: translateY(-2px); box-shadow: var(--app-shadow-sm);
	}
	.quick-btn:active { transform: scale(0.96); }
	.quick-btn-danger:hover {
		border-color: var(--app-danger); color: var(--app-danger);
		background: var(--app-danger-light);
	}

	.candy-form-card {
		border: 2px solid var(--app-border);
		border-radius: var(--app-radius-lg);
		padding: 28px 24px; margin: 0;
		background: var(--app-card-bg);
		box-shadow: var(--app-shadow);

		:deep(.el-form-item) {
			margin: 0 0 20px;
			.el-form-item__label { color: var(--app-text-main); font-weight: 600; }
			.el-form-item__content {
				display: flex; justify-content: flex-start; align-items: center; flex-wrap: wrap;
			}
			.list_inp, .list_sel { width: min(100%, 520px); }
			:deep(.el-upload--picture-card), :deep(.el-upload-list__item) {
				border-radius: var(--app-radius-sm);
				border: 2px dashed var(--app-border);
				background: var(--app-primary-light);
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

	@media (max-width: 768px) {
		.candy-form-card {
			padding: 18px 14px; border-radius: var(--app-radius);
			:deep(.el-form-item .el-form-item__content) { width: 100%; }
			:deep(.list_inp), :deep(.list_sel) { width: 100% !important; }
			.form-btn-box .candy-submit-btn { width: 100%; }
		}
	}
</style>
