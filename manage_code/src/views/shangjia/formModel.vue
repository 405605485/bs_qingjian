<template>
	<div>
		<el-dialog v-model="formVisible" :title="formTitle" width="820px" destroy-on-close>
			<el-form class="formModel_form" ref="formRef" :model="form" label-width="110px" :rules="rules">
				<el-row :gutter="16">
					<el-col :span="12">
						<el-form-item label="账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" placeholder="登录账号"
								:readonly="!isAdd || disabledForm.zhanghao" />
						</el-form-item>
					</el-col>
					<el-col :span="12" v-if="isAdd">
						<el-form-item label="密码" prop="mima">
							<el-input class="list_inp" v-model="form.mima" placeholder="登录密码"
								type="password" show-password :readonly="disabledForm.mima" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="商家姓名" prop="shangjiaxingming">
							<el-input class="list_inp" v-model="form.shangjiaxingming" placeholder="商家姓名"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="店铺名称" prop="dianpumingcheng">
							<el-input class="list_inp" v-model="form.dianpumingcheng" placeholder="店铺名称"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="性别" prop="xingbie">
							<el-select class="list_sel" v-model="form.xingbie" placeholder="请选择" :disabled="!isAdd">
								<el-option label="男" value="男" />
								<el-option label="女" value="女" />
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="手机" prop="shouji">
							<el-input class="list_inp" v-model="form.shouji" placeholder="手机号码"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="邮箱" prop="youxiang">
							<el-input class="list_inp" v-model="form.youxiang" placeholder="邮箱地址"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="身份证号" prop="shenfenzheng">
							<el-input class="list_inp" v-model="form.shenfenzheng" placeholder="身份证号"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="经营范围" prop="jingyingfanwei">
							<el-input class="list_inp" v-model="form.jingyingfanwei" placeholder="经营范围"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="余额" prop="money">
							<el-input class="list_inp" v-model="form.money" placeholder="余额"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="账号状态" prop="status">
							<el-select class="list_sel" v-model="form.status" placeholder="账号状态" :disabled="!isAdd">
								<el-option label="正常" value="正常" />
								<el-option label="禁用" value="禁用" />
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="审核状态" prop="shenheStatus">
							<el-select class="list_sel" v-model="form.shenheStatus" placeholder="审核状态" :disabled="!isAdd">
								<el-option label="待审核" value="待审核" />
								<el-option label="已通过" value="已通过" />
								<el-option label="已驳回" value="已驳回" />
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="24" v-if="form.shenheStatus === '已驳回'">
						<el-form-item label="驳回备注" prop="shenheRemark">
							<el-input class="list_inp" v-model="form.shenheRemark" placeholder="驳回原因"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="头像" prop="touxiang">
							<uploads
								:disabled="!isAdd"
								action="file/upload"
								tip="请上传头像"
								:limit="1"
								style="width:100%;text-align:left"
								:fileUrls="form.touxiang || ''"
								@change="touxiangUploadSuccess" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="营业执照" prop="yingyezhizhao">
							<uploads
								:disabled="!isAdd"
								action="file/upload"
								tip="请上传营业执照"
								:limit="1"
								style="width:100%;text-align:left"
								:fileUrls="form.yingyezhizhao || ''"
								@change="yingyezhizhaoUploadSuccess" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="店铺图片" prop="dianputupian">
							<uploads
								:disabled="!isAdd"
								action="file/upload"
								tip="请上传店铺图片"
								:limit="3"
								style="width:100%;text-align:left"
								:fileUrls="form.dianputupian || ''"
								@change="dianputupianUploadSuccess" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="店铺介绍" prop="dianpujieshao">
							<el-input class="list_inp" type="textarea" :rows="3"
								v-model="form.dianpujieshao" placeholder="店铺介绍"
								:readonly="!isAdd" />
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>
			<template #footer v-if="isAdd">
				<span class="formModel_btn_box">
					<button class="formModel_cancel" @click="closeClick">取消</button>
					<button class="formModel_confirm" @click="save">提交</button>
				</span>
			</template>
		</el-dialog>
	</div>
</template>

<script setup>
	import { ref, getCurrentInstance } from 'vue'
	const context = getCurrentInstance()?.appContext.config.globalProperties
	const emit = defineEmits(['formModelChange'])

	const tableName = 'shangjia'
	const formName = '商家'

	const formVisible = ref(false)
	const isAdd = ref(false)
	const formTitle = ref('')
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')
	const form = ref({})
	const disabledForm = ref({ zhanghao: false, mima: false })

	const validateMobile = (rule, value, callback) => {
		if (!value) { callback(); return }
		if (!context?.$toolUtil.isMobile(value)) callback(new Error('请输入正确的手机号码'))
		else callback()
	}
	const validateNumber = (rule, value, callback) => {
		if (!value) { callback(); return }
		if (!context?.$toolUtil.isNumber(value)) callback(new Error('请输入数字'))
		else callback()
	}

	const rules = ref({
		zhanghao: [{ required: true, message: '账号不能为空', trigger: 'blur' }],
		mima: [{ required: true, message: '密码不能为空', trigger: 'blur' }],
		shouji: [{ validator: validateMobile, trigger: 'blur' }],
		money: [{ validator: validateNumber, trigger: 'blur' }],
	})

	const resetForm = () => {
		form.value = {
			zhanghao: '', mima: '', shangjiaxingming: '', dianpumingcheng: '',
			xingbie: '', shouji: '', youxiang: '', shenfenzheng: '',
			touxiang: '', dianpujieshao: '', dianputupian: '', jingyingfanwei: '',
			yingyezhizhao: '', money: 0, status: '正常', shenheStatus: '待审核', shenheRemark: ''
		}
		disabledForm.value = { zhanghao: false, mima: false }
	}

	const getInfo = () => {
		context?.$http({ url: `${tableName}/info/${id.value}`, method: 'get' }).then(res => {
			form.value = res.data.data
			formVisible.value = true
		})
	}

	const init = (formId = null, formType = 'add') => {
		resetForm()
		type.value = formType
		if (formId) id.value = formId
		if (formType === 'add') {
			isAdd.value = true
			formTitle.value = '新增' + formName
			formVisible.value = true
		} else if (formType === 'info') {
			isAdd.value = false
			formTitle.value = '查看' + formName
			getInfo()
		} else if (formType === 'edit') {
			isAdd.value = true
			formTitle.value = '修改' + formName
			getInfo()
		}
	}
	defineExpose({ init })

	const closeClick = () => { formVisible.value = false }

	const touxiangUploadSuccess = (e) => { form.value.touxiang = e }
	const yingyezhizhaoUploadSuccess = (e) => { form.value.yingyezhizhao = e }
	const dianputupianUploadSuccess = (e) => { form.value.dianputupian = e }

	const save = () => {
		if (form.value.touxiang) form.value.touxiang = form.value.touxiang.replace(new RegExp(context?.$config.url, 'g'), '')
		if (form.value.yingyezhizhao) form.value.yingyezhizhao = form.value.yingyezhizhao.replace(new RegExp(context?.$config.url, 'g'), '')
		if (form.value.dianputupian) form.value.dianputupian = form.value.dianputupian.replace(new RegExp(context?.$config.url, 'g'), '')

		formRef.value.validate((valid) => {
			if (!valid) return
			context?.$http({
				url: `${tableName}/${!form.value.id ? 'save' : 'update'}`,
				method: 'post',
				data: form.value
			}).then(() => {
				context?.$toolUtil.message('操作成功', 'success', () => {
					formVisible.value = false
					emit('formModelChange')
				})
			})
		})
	}
</script>
