<template>
	<div>
		<el-dialog v-model="formVisible" :title="formTitle" :width="dialogWidth" class="goods-detail-dialog" destroy-on-close :fullscreen='false'>
			<el-form :class="['formModel_form', { 'is-info-layout': isInfoLayout }]" ref="formRef" :model="form" label-width="$template2.back.add.form.base.labelWidth" :rules="rules">
				<div v-if="isInfoLayout" class="detail_right_panel">
					<el-form-item class="goods_detail_item" label="商品详情" prop="shangpinxiangqing">
						<editor :value="form.shangpinxiangqing" placeholder="请输入商品详情" :readonly="!isAdd||disabledForm.shangpinxiangqing?true:false"
							class="list_editor detail_editor" @change="(e)=>editorChange(e,'shangpinxiangqing')"></editor>
					</el-form-item>
				</div>
				<el-row class="goods-main-row">
					<el-col :span="24">
						<el-form-item label="账号" prop="zhanghao">
							<el-input class="list_inp" v-model="form.zhanghao" placeholder="账号"
								 type="text" 								:readonly="!isAdd||disabledForm.zhanghao?true:false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="商品标题" prop="shangpinbiaoti">
							<el-input class="list_inp" v-model="form.shangpinbiaoti" placeholder="商品标题"
								 type="text" 								:readonly="!isAdd||disabledForm.shangpinbiaoti?true:false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="商品成色" prop="shangpinchengse">
							<el-select
								class="list_sel"
								:disabled="!isAdd||disabledForm.shangpinchengse?true:false"
								v-model="form.shangpinchengse" 
								placeholder="请选择商品成色"
								>
								<el-option v-for="(item,index) in shangpinchengseLists" :label="item"
									:value="item"
									>
								</el-option>
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="品牌" prop="pinpai">
							<el-input class="list_inp" v-model="form.pinpai" placeholder="品牌"
								 type="text" 								:readonly="!isAdd||disabledForm.pinpai?true:false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="商品类型" prop="shangpinleixing">
							<el-select
								class="list_sel"
								:disabled="!isAdd||disabledForm.shangpinleixing?true:false"
								v-model="form.shangpinleixing" 
								placeholder="请选择商品类型"
								>
								<el-option v-for="(item,index) in shangpinleixingLists" :label="item"
									:value="item"
									>
								</el-option>
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="商品图片" prop="shangpintupian">
							<uploads
								:disabled="!isAdd||disabledForm.shangpintupian?true:false"
								action="file/upload" 
								tip="请上传商品图片" 
								:limit="3" 
								style="width: 100%;text-align: left;"
								:fileUrls="form.shangpintupian?form.shangpintupian:''" 
								@change="shangpintupianUploadSuccess">
							</uploads>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="价格" prop="price">
							<el-input class="list_inp" v-model.number="form.price" placeholder="价格"
								 type="number" 								:readonly="!isAdd||disabledForm.price?true:false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="单限" prop="onelimittimes">
							<el-input class="list_inp" v-model.number="form.onelimittimes" placeholder="单限"
								 type="text" 								:readonly="!isAdd||disabledForm.onelimittimes?true:false" />
						</el-form-item>
					</el-col>

					<el-col :span="24">
						<el-form-item label="库存" prop="alllimittimes">
							<el-input class="list_inp" v-model.number="form.alllimittimes" placeholder="库存"
								 type="text" 								:readonly="!isAdd||disabledForm.alllimittimes?true:false" />
						</el-form-item>
					</el-col>

					<el-col :span="24" v-if="!isInfoLayout">
						<el-form-item label="商品详情" prop="shangpinxiangqing">
							<editor :value="form.shangpinxiangqing" placeholder="请输入商品详情" :readonly="!isAdd||disabledForm.shangpinxiangqing?true:false"
								class="list_editor" @change="(e)=>editorChange(e,'shangpinxiangqing')"></editor>
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>

			<div v-if="type==='info'" class="goods-comment-panel">
				<div class="comment-head">评论列表</div>
				<div v-loading="commentLoading" class="comment-list">
					<div v-if="!commentList.length" class="comment-empty">暂无评论</div>
					<div v-for="comment in commentList" :key="comment.id" class="comment-item">
						<div class="comment-meta">
							<span class="comment-user">{{ comment.nickname || '用户' }}</span>
							<span class="comment-time">{{ comment.addtime || '' }}</span>
						</div>
						<div class="comment-content">{{ comment.content }}</div>
					</div>
				</div>
				<div class="comment-add">
					<el-input
						v-model="commentContent"
						type="textarea"
						:rows="3"
						maxlength="300"
						show-word-limit
						placeholder="请输入评论内容"
					/>
					<div class="comment-actions">
						<el-button type="primary" :loading="commentSubmitting" @click="submitComment">发表评论</el-button>
					</div>
				</div>
			</div>
			<template #footer v-if="isAdd||type=='logistics'||type=='reply'||type=='info'">
				<span class="formModel_btn_box">
					<template v-if="type=='info'&&isBuyer">
						<el-button class="formModel_cancel" @click="closeClick">关闭</el-button>
						<el-button type="warning" @click="toggleStoreup">{{ storeuped ? '取消收藏' : '收藏' }}</el-button>
						<el-button type="primary" @click="addToCart">加入购物车</el-button>
						<el-button class="formModel_confirm" type="success" @click="buyNow">立即下单</el-button>
					</template>
					<template v-else-if="type=='info'">
						<el-button class="formModel_cancel" @click="closeClick">关闭</el-button>
					</template>
					<template v-else>
						<el-button class="formModel_cancel" @click="closeClick">取消</el-button>
						<el-button class="formModel_confirm" type="primary" @click="save">提交</el-button>
					</template>
				</span>
			</template>
		</el-dialog>
	</div>
</template>
<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance,
		nextTick,
		computed,
		defineEmits
	} from 'vue'
	const context = getCurrentInstance()?.appContext.config.globalProperties;	
	const emit = defineEmits(['formModelChange'])
	//鍩虹淇℃伅
	const tableName = 'shangpinxinxi'
	const formName = '商品信息'
	//鍩虹淇℃伅
	//form琛ㄥ崟
	const form = ref({})
	const disabledForm = ref({
		zhanghao : false,
		shangpinbiaoti : false,
		shangpinchengse : false,
		pinpai : false,
		shangpinleixing : false,
		shangpintupian : false,
		shangpinxiangqing : false,
		storeupnum : false,
		price : false,
		onelimittimes : false,
		alllimittimes : false,
	})
	const formVisible = ref(false)
	const isAdd = ref(false)
	const formTitle = ref('')
	//琛ㄥ崟楠岃瘉
	//鍖归厤鏁存暟
	const validateIntNumber = (rule, value, callback) => {
		if (!value) {
			callback();
		} else if (!context?.$toolUtil.isIntNumer(value)) {
			callback(new Error("请输入整数"));
		} else {
			callback();
		}
	}
	//鍖归厤鏁板瓧
	const validateNumber = (rule, value, callback) => {
		if(!value){
			callback();
		} else if (!context?.$toolUtil.isNumber(value)) {
			callback(new Error("请输入数字"));
		} else {
			callback();
		}
	}
	//鍖归厤鎵嬫満鍙风爜
	const validateMobile = (rule, value, callback) => {
		if(!value){
			callback();
		} else if (!context?.$toolUtil.isMobile(value)) {
			callback(new Error("请输入正确的手机号"));
		} else {
			callback();
		}
	}
	//鍖归厤鐢佃瘽鍙风爜
	const validatePhone = (rule, value, callback) => {
		if(!value){
			callback();
		} else if (!context?.$toolUtil.isPhone(value)) {
			callback(new Error("请输入正确的电话号"));
		} else {
			callback();
		}
	}
	//鍖归厤閭
	const validateEmail = (rule, value, callback) => {
		if(!value){
			callback();
		} else if (!context?.$toolUtil.isEmail(value)) {
			callback(new Error("请输入正确的邮箱地址"));
		} else {
			callback();
		}
	}
	//鍖归厤韬唤璇?
	const validateIdCard = (rule, value, callback) => {
		if(!value){
			callback();
		} else if (!context?.$toolUtil.checkIdCard(value)) {
			callback(new Error("请输入正确的身份证号码"));
		} else {
			callback();
		}
	}
	//鍖归厤缃戠珯鍦板潃
	const validateUrl = (rule, value, callback) => {
		if(!value){
			callback();
		} else if (!context?.$toolUtil.isURL(value)) {
			callback(new Error("请输入正确的URL地址"));
		} else {
			callback();
		}
	}
	const rules = ref({
		zhanghao: [
		],
		shangpinbiaoti: [
		],
		shangpinchengse: [
		],
		pinpai: [
		],
		shangpinleixing: [
		],
		shangpintupian: [
		],
		shangpinxiangqing: [
		],
		storeupnum: [
			{ validator: validateIntNumber, trigger: 'blur' },
		],
		price: [
			{ validator: validateNumber, trigger: 'blur' },
		],
		onelimittimes: [
			{ validator: validateIntNumber, trigger: 'blur' },
		],
		alllimittimes: [
			{ validator: validateIntNumber, trigger: 'blur' },
		],
	})
	//琛ㄥ崟楠岃瘉
	
	const formRef = ref(null)
	const id = ref(0)
	const type = ref('')
	const isInfoLayout = computed(() => type.value === 'info')
	const dialogWidth = computed(() => '80%')
	const role = ref(context?.$toolUtil?.storageGet('role') || '')
	const isBuyer = computed(() => role.value === '鐢ㄦ埛')
	const storeuped = ref(false)
	const storeupId = ref(null)
	const commentLoading = ref(false)
	const commentSubmitting = ref(false)
	const commentList = ref([])
	const commentContent = ref('')
	const sessionUser = ref({})
	//鍟嗗搧鎴愯壊鍒楄〃
	const shangpinchengseLists = ref([])
	//鍟嗗搧绫诲瀷鍒楄〃
	const shangpinleixingLists = ref([])
	//鍟嗗搧鍥剧墖涓婁紶鍥炶皟
	const shangpintupianUploadSuccess=(e)=>{
		form.value.shangpintupian = e
	}
	//methods

	//鑾峰彇鍞竴鏍囪瘑
	const getUUID =()=> {
      return new Date().getTime();
    }
	//閲嶇疆
	const resetForm = () => {
		form.value = {
			zhanghao: '',
			shangpinbiaoti: '',
			shangpinchengse: '',
			pinpai: '',
			shangpinleixing: '',
			shangpintupian: '',
			shangpinxiangqing: '',
			status: '寰呭',
			storeupnum: '0',
			price: '0',
			onelimittimes: '0',
			alllimittimes: '1',
		}
	}
	//鑾峰彇info
	const getInfo = ()=>{
		context?.$http({
			url: `${tableName}/info/${id.value}`,
			method: 'get'
		}).then(res => {
			let reg=new RegExp('../../../file','g')
			res.data.data.shangpinxiangqing = res.data.data.shangpinxiangqing?(res.data.data.shangpinxiangqing.replace(reg,'../../../cl27359140/file')):'';
			form.value = res.data.data
			if (type.value === 'info' && isBuyer.value) {
				checkStoreup()
			}
			if (type.value === 'info') {
				fetchComments()
			}
			formVisible.value = true
		})
	}

	const firstPic = computed(() => {
		const p = form.value?.shangpintupian
		if (!p) return ''
		return String(p).split(',')[0]
	})

	const checkStoreup = async () => {
		storeuped.value = false
		storeupId.value = null
		try {
			const res = await context?.$http({
				url: `storeup/page`,
				method: 'get',
				params: {
					page: 1,
					limit: 1,
					refid: id.value,
					tablename: tableName,
					type: '1',
					sort: 'id',
					order: 'desc'
				}
			})
			const list = res?.data?.data?.list || []
			if (list.length) {
				storeuped.value = true
				storeupId.value = list[0].id
			}
		} catch (e) {}
	}

	const toggleStoreup = async () => {
		if (!isBuyer.value) return
		if (storeuped.value && storeupId.value) {
			await context?.$http({ url: 'storeup/delete', method: 'post', data: [storeupId.value] })
			storeuped.value = false
			storeupId.value = null
			return context?.$toolUtil.message('已取消收藏', 'success')
		}
		await context?.$http({
			url: 'storeup/add',
			method: 'post',
			data: {
				refid: id.value,
				tablename: tableName,
				name: form.value?.shangpinbiaoti || '',
				picture: firstPic.value || '',
				type: '1',
				remark: '',
			}
		})
		storeuped.value = true
		context?.$toolUtil.message('收藏成功', 'success', () => checkStoreup())
	}

	const addToCart = async () => {
		if (!isBuyer.value) return
		await context?.$http({
			url: 'cart/add',
			method: 'post',
			data: {
				tablename: tableName,
				goodid: id.value,
				goodname: form.value?.shangpinbiaoti || '',
				picture: firstPic.value || '',
				buynumber: 1,
				price: Number(form.value?.price || 0),
				discountprice: null,
				zhanghao: form.value?.zhanghao || ''
			}
		})
		context?.$toolUtil.message('已加入购物车', 'success')
	}

	const buyNow = async () => {
		if (!isBuyer.value) return
		const price = Number(form.value?.price || 0)
		if (price <= 0) return context?.$toolUtil.message('商品价格异常', 'error')
		if (Number(form.value?.alllimittimes || 0) <= 0) return context?.$toolUtil.message('库存不足', 'error')
		const orderid = String(new Date().getTime())
		await context?.$http({
			url: 'orders/add',
			method: 'post',
			data: {
				picture: firstPic.value || '',
				buynumber: 1,
				price,
				discountprice: price,
				total: price,
				discounttotal: price,
				type: '浣欓',
				status: '未支付',
				address: '',
				tel: '',
				consignee: '',
				remark: '',
				logistics: '',
				orderid,
				tablename: tableName,
				goodid: id.value,
				goodname: form.value?.shangpinbiaoti || '',
				zhanghao: form.value?.zhanghao || ''
			}
		})
		context?.$toolUtil.message('下单成功，请到订单中完成支付', 'success', () => {
			closeClick()
			context?.$router?.push('/orders')
		})
	}
	const fetchComments = async () => {
		if (!id.value) return
		commentLoading.value = true
		try {
			const res = await context?.$http({
				url: `discussshangpinxinxi/list`,
				method: 'get',
				params: {
					page: 1,
					limit: 200,
					sort: 'id',
					order: 'desc',
					refid: id.value,
					status: 1
				}
			})
			const rows = res?.data?.data?.list || []
			commentList.value = rows.sort((a, b) => Number(a.id || 0) - Number(b.id || 0))
		} catch (e) {
			commentList.value = []
		} finally {
			commentLoading.value = false
		}
	}
	const resolveCommentNickname = () => {
		const u = sessionUser.value || {}
		return u.nickname || u.yonghuxingming || u.shangjiaxingming || u.username || u.zhanghao || context?.$toolUtil?.storageGet('adminName') || '用户'
	}
	const resolveCommentAvatar = () => {
		const u = sessionUser.value || {}
		return u.touxiang || u.avatar || ''
	}
	const submitComment = async () => {
		const content = String(commentContent.value || '').trim()
		if (!content) {
			context?.$toolUtil?.message('请输入评论内容', 'warning')
			return
		}
		commentSubmitting.value = true
		try {
			await context?.$http({
				url: `discussshangpinxinxi/save`,
				method: 'post',
				data: {
					refid: id.value,
					content: context?.$toolUtil?.sanitizeText ? context.$toolUtil.sanitizeText(content) : content,
					nickname: resolveCommentNickname(),
					avatarurl: resolveCommentAvatar()
				}
			})
			commentContent.value = ''
			context?.$toolUtil?.message('评论成功', 'success')
			fetchComments()
		} finally {
			commentSubmitting.value = false
		}
	}
	const crossRow = ref('')
	const crossTable = ref('')
	const crossTips = ref('')
	const crossColumnName = ref('')
	const crossColumnValue = ref('')
	//鍒濆鍖?
	const init=(formId=null,formType='add',formNames='',row=null,table=null,statusColumnName=null,tips=null,statusColumnValue=null)=>{
		resetForm()
		if(formId){
			id.value = formId
			type.value = formType
		}
		if(formType == 'add'){
			isAdd.value = true
			formTitle.value = '新增' + formName
			formVisible.value = true
		}else if(formType == 'info'){
			isAdd.value = false
			formTitle.value = '查看' + formName
			getInfo()
		}else if(formType == 'edit'){
			isAdd.value = true
			formTitle.value = '修改' + formName
			getInfo()
		}
		else if(formType == 'cross'){
			isAdd.value = true
			formTitle.value = formNames
			// getInfo()
			for(let x in row){
				if(x=='zhanghao'){
					form.value.zhanghao = row[x];
					disabledForm.value.zhanghao = true;
					continue;
				}
				if(x=='shangpinbiaoti'){
					form.value.shangpinbiaoti = row[x];
					disabledForm.value.shangpinbiaoti = true;
					continue;
				}
				if(x=='shangpinchengse'){
					form.value.shangpinchengse = row[x];
					disabledForm.value.shangpinchengse = true;
					continue;
				}
				if(x=='pinpai'){
					form.value.pinpai = row[x];
					disabledForm.value.pinpai = true;
					continue;
				}
				if(x=='shangpinleixing'){
					form.value.shangpinleixing = row[x];
					disabledForm.value.shangpinleixing = true;
					continue;
				}
				if(x=='shangpintupian'){
					form.value.shangpintupian = row[x];
					disabledForm.value.shangpintupian = true;
					continue;
				}
				if(x=='shangpinxiangqing'){
					form.value.shangpinxiangqing = row[x];
					disabledForm.value.shangpinxiangqing = true;
					continue;
				}
				if(x=='storeupnum'){
					form.value.storeupnum = row[x];
					disabledForm.value.storeupnum = true;
					continue;
				}
				if(x=='price'){
					form.value.price = row[x];
					disabledForm.value.price = true;
					continue;
				}
				if(x=='onelimittimes'){
					form.value.onelimittimes = row[x];
					disabledForm.value.onelimittimes = true;
					continue;
				}
				if(x=='alllimittimes'){
					form.value.alllimittimes = row[x];
					disabledForm.value.alllimittimes = true;
					continue;
				}
			}
			if(row){
				crossRow.value = row
			}
			if(table){
				crossTable.value = table
			}
			if(tips){
				crossTips.value = tips
			}
			if(statusColumnName){
				crossColumnName.value = statusColumnName
			}
			if(statusColumnValue){
				crossColumnValue.value = statusColumnValue
			}
			form.value.storeupnum='0'
			form.value.price='0'
			form.value.onelimittimes='0'
			form.value.alllimittimes='1'
			formVisible.value = true
		}

		context?.$http({
			url: `${context?.$toolUtil.storageGet('sessionTable')}/session`,
			method: 'get'
		}).then(res => {
			var json = res.data.data
			sessionUser.value = json || {}
			if(json.hasOwnProperty('zhanghao') && context?.$toolUtil.storageGet('role') !== '管理员'){
				form.value.zhanghao = json.zhanghao
				disabledForm.value.zhanghao = true;
			}
		})
		shangpinchengseLists.value = "全新,轻微使用痕迹,明显使用痕迹".split(',')
		context?.$http({
			url: `option/shangpinleixing/leixing`,
			method: 'get'
		}).then(res=>{
			shangpinleixingLists.value = res.data.data
		})
	}
	//鍒濆鍖?
	//澹版槑鐖剁骇璋冪敤
	defineExpose({
		init
	})
	//鍏抽棴
	const closeClick = () => {
		formVisible.value = false
		commentContent.value = ''
		commentList.value = []
	}
	//瀵屾枃鏈?
	const editorChange = (e,name) =>{
		if (name === 'shangpinxiangqing') {
			form.value[name] = context?.$toolUtil.sanitizeHtml(e)
			return
		}
		form.value[name] = e
	}
	//鎻愪氦
	const save=()=>{
		form.value = context?.$toolUtil.sanitizeObject(form.value, [
			'zhanghao',
			'shangpinbiaoti',
			'shangpinchengse',
			'pinpai',
			'shangpinleixing'
		])
		form.value.shangpinxiangqing = context?.$toolUtil.sanitizeHtml(form.value.shangpinxiangqing)
		if (!form.value.status) {
			form.value.status = '寰呭'
		}
		if(form.value.shangpintupian!=null) {
			form.value.shangpintupian = form.value.shangpintupian.replace(new RegExp(context?.$config.url,"g"),"");
		}
		var table = crossTable.value
		var objcross = JSON.parse(JSON.stringify(crossRow.value))
		let crossUserId = ''
		let crossRefId = ''
		let crossOptNum = ''
		if(type.value == 'cross'){
			if(crossColumnName.value!=''){
				if(!crossColumnName.value.startsWith('[')){
					for(let o in objcross){
						if(o == crossColumnName.value){
							objcross[o] = crossColumnValue.value
						}
					}
					//淇敼璺ㄨ〃鏁版嵁
					changeCrossData(objcross)
				}else{
					crossUserId = context?.$toolUtil.storageGet('userid')
					crossRefId = objcross['id']
					crossOptNum = crossColumnName.value.replace(/\[/,"").replace(/\]/,"")
				}
			}
		}
		formRef.value.validate((valid)=>{
			if(valid){
				if(crossUserId&&crossRefId){
					form.value.crossuserid = crossUserId
					form.value.crossrefid = crossRefId
					let params = {
						page: 1,
						limit: 1000, 
						crossuserid:form.value.crossuserid,
						crossrefid:form.value.crossrefid,
					}
					context?.$http({
						url: `${tableName}/page`,
						method: 'get', 
						params: params 
					}).then(res=>{
						if(res.data.data.total>=crossOptNum){
							context?.$toolUtil.message(`${crossTips.value}`,'error')
							return false
						}else{
							context?.$http({
								url: `${tableName}/${!form.value.id ? "save" : "update"}`,
								method: 'post', 
								data: form.value 
							}).then(res=>{
								context?.$toolUtil.message(`操作成功`,'success',()=>{
									formVisible.value = false
									emit('formModelChange')
								})
							})
						}
					})
				}else{
					context?.$http({
						url: `${tableName}/${!form.value.id ? "save" : "update"}`,
						method: 'post', 
						data: form.value 
					}).then(res=>{
						context?.$toolUtil.message(`操作成功`,'success',()=>{
							formVisible.value = false
							emit('formModelChange')
						})
					})
				}
			}
		})
	}
	//淇敼璺ㄨ〃鏁版嵁
	const changeCrossData=(row)=>{
		context?.$http({
			url: `${crossTable.value}/update`,
			method: 'post',
			data: row
		}).then(res=>{})
	}
</script>
<style lang="scss" scoped>
	:deep(.goods-detail-dialog) {
		max-width: 1280px;
	}
	:deep(.goods-detail-dialog .el-dialog__body) {
		max-height: 84vh;
		overflow-y: auto;
		padding-top: 12px;
	}

	.detail_right_panel {
		position: absolute;
		top: 40px;
		right: 30px;
		width: 38%;
	}
	.detail_right_panel :deep(.el-form-item) {
		margin: 0;
		align-items: flex-start;
	}
	.detail_right_panel :deep(.el-form-item__content) {
		width: calc(100% - 120px);
		align-items: flex-start;
	}
	.detail_editor {
		width: 100%;
	}
	.detail_right_panel :deep(.w-e-text-container) {
		height: 460px !important;
	}
	.goods-comment-panel {
		margin-top: 14px;
		padding: 16px;
		border: 1px solid #e6edf3;
		border-radius: 10px;
		background: #fafcfe;
	}
	.comment-head {
		font-size: 15px;
		font-weight: 700;
		color: #1f2d3d;
		margin-bottom: 10px;
	}
	.comment-list {
		max-height: 240px;
		overflow-y: auto;
		padding-right: 4px;
	}
	.comment-empty {
		color: #909399;
		font-size: 13px;
		padding: 16px 0;
	}
	.comment-item {
		padding: 10px 0;
		border-bottom: 1px dashed #e6edf3;
	}
	.comment-item:last-child {
		border-bottom: none;
	}
	.comment-meta {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 8px;
	}
	.comment-user {
		color: #34495e;
		font-size: 13px;
		font-weight: 700;
	}
	.comment-time {
		color: #9aa5b1;
		font-size: 12px;
	}
	.comment-content {
		margin-top: 6px;
		color: #2c3e50;
		font-size: 13px;
		line-height: 1.6;
		white-space: pre-wrap;
		word-break: break-word;
	}
	.comment-add {
		margin-top: 12px;
	}
	.comment-actions {
		margin-top: 10px;
		display: flex;
		justify-content: flex-end;
	}

	// 琛ㄥ崟
	.formModel_form{
		position: relative;
		border: 1px solid rgba(254, 182, 203, 0.5);
		border-radius: 0px;
		padding: 40px 30px;
		margin: 0;
		background: #fff;
		// form item
		:deep(.el-form-item) {
			margin: 0 150px 20px 0;
			background: none;
			display: flex;
			//label
			.el-form-item__label {
			 color: #666;
			 background: none;
			 font-weight: 500;
			 display: block;
			 width: 150px;
			 text-align: right;
			 min-width: 150px;
			}
			// 鍐呭鐩掑瓙
			.el-form-item__content {
				display: flex;
				width: calc(100% - 120px);
				justify-content: flex-start;
				align-items: center;
				flex-wrap: wrap;
				// 杈撳叆妗?
				.list_inp {
					border: 0px solid rgba(255, 255, 255, 0.25);
					border-radius: 0px;
					padding: 0 10px;
					color: #666;
					background: rgba(0, 0, 0, 0.1);
					width: auto;
					line-height: 36px;
					box-sizing: border-box;
					height: 36px;
					//鍘绘帀榛樿鏍峰紡
					.el-input__wrapper{
						border: none;
						box-shadow: none;
						background: none;
						border-radius: 0;
						height: 100%;
						padding: 0;
					}
					.is-focus {
						box-shadow: none !important;
					}
				}
				// 涓嬫媺妗?
				.list_sel {
					border: 1px solid rgba(255, 255, 255, 0.25);
					border-radius: 0px;
					padding: 0 10px;
					color: #666;
					background: rgba(0, 0, 0, 0.1);
					width: auto;
					line-height: 36px;
					box-sizing: border-box;
					//鍘绘帀榛樿鏍峰紡
					.select-trigger{
						height: 100%;
						.el-input{
							height: 100%;
							.el-input__wrapper{
								border: none;
								box-shadow: none;
								background: none;
								border-radius: 0;
								height: 100%;
								padding: 0;
							}
							.is-focus {
								box-shadow: none !important;
							}
						}
					}
				}
				// 瀵屾枃鏈?
				.list_editor {
					border-radius: 0;
					padding: 0;
					margin: 0;
					color: #666;
					background: rgba(0, 0, 0, 0.1);
					width: 100%;
					border-color: #ccc;
					border-width: 0;
					border-style: solid;
					height: auto;
				}
				//鍥剧墖涓婁紶鏍峰紡
				.el-upload-list  {
					//鎻愮ず璇?
					.el-upload__tip {
						margin: 7px 0 0;
						color: #999;
						display: flex;
						font-size: 14px;
						justify-content: flex-start;
						align-items: center;
					}
					//澶栭儴鐩掑瓙
					.el-upload--picture-card {
						border: 1px solid rgba(255, 255, 255, 0.25);
						cursor: pointer;
						border-radius: 0px;
						background: rgba(0, 0, 0, 0.1);
						width: 120px;
						line-height: 70px;
						text-align: center;
						height: 60px;
						//鍥炬爣
						.el-icon{
							color: #999;
							font-size: 26px;
						}
					}
					.el-upload-list__item {
						border: 1px solid rgba(255, 255, 255, 0.25);
						cursor: pointer;
						border-radius: 0px;
						background: rgba(0, 0, 0, 0.1);
						width: 120px;
						line-height: 70px;
						text-align: center;
						height: 60px;
					}
				}
			}
		}
	}
	.formModel_form.is-info-layout {
		padding-right: 42%;
	}
	.formModel_form.is-info-layout :deep(.el-form-item) {
		margin-right: 24px;
	}

	@media (max-width: 1200px) {
		.formModel_form.is-info-layout {
			padding-right: 30px;
		}
		.detail_right_panel {
			position: static;
			width: 100%;
			margin-bottom: 20px;
		}
		.detail_right_panel :deep(.el-form-item) {
			margin: 0 0 20px 0;
		}
	}
	// 鎸夐挳鐩掑瓙
	.formModel_btn_box {
		display: flex;
		width: 100%;
		justify-content: center;
		align-items: center;
		.formModel_cancel {
			border: 1px solid #d43f3a;
			cursor: pointer;
			border-radius: 3px;
			padding: 0 24px;
			margin: 0 20px 0 0;
			outline: none;
			color: #fff;
			background: rgba(217, 83, 79, 0.45);
			width: auto;
			font-size: 14px;
			min-width: 100px;
			height: 36px;
		}
		.formModel_cancel:hover {
		}
		
		.formModel_confirm {
			border: 1px solid #357ebd;
			cursor: pointer;
			border-radius: 3px;
			padding: 0 24px;
			margin: 0 20px 0 0;
			outline: none;
			color: #fff;
			background: rgba(66, 139, 202, 0.55);
			width: auto;
			font-size: 14px;
			min-width: 100px;
			height: 36px;
		}
		.formModel_confirm:hover {
		}
	}

	/* Theme-aligned overrides for product detail dialog */
	:deep(.goods-detail-dialog .el-dialog) {
		border-radius: 16px;
		overflow: hidden;
		background: #f4f8f7;
	}
	:deep(.goods-detail-dialog .el-dialog__header) {
		padding: 16px 20px;
		margin: 0;
		background: #eaf4f1;
		border-bottom: 1px solid #d5e7e2;
	}
	:deep(.goods-detail-dialog .el-dialog__title) {
		color: #1f3b35;
		font-weight: 700;
		font-size: 18px;
	}
	:deep(.goods-detail-dialog .el-dialog__body) {
		padding: 16px 18px 10px !important;
		max-height: 82vh;
		overflow-y: auto;
	}
	:deep(.goods-detail-dialog .el-dialog__footer) {
		padding: 14px 18px 18px;
		background: #eaf1ef;
		border-top: 1px solid #d5e1dd;
	}

	.formModel_form {
		border: 1px solid #d8e8e3 !important;
		border-radius: 14px !important;
		padding: 16px !important;
		background: #ffffff !important;
	}
	.formModel_form.is-info-layout {
		display: grid;
		grid-template-columns: minmax(0, 1fr) 360px;
		gap: 14px;
		padding-right: 16px !important;
	}
	.formModel_form.is-info-layout .goods-main-row {
		grid-column: 1;
		margin: 0;
	}
	.formModel_form.is-info-layout .detail_right_panel {
		position: static;
		top: auto;
		right: auto;
		width: 100%;
		grid-column: 2;
		grid-row: 1;
		margin: 0;
	}
	.formModel_form :deep(.el-form-item) {
		margin: 0 0 12px 0 !important;
	}
	.formModel_form :deep(.el-form-item__label) {
		width: 92px !important;
		min-width: 92px !important;
		color: #35524b !important;
		font-weight: 700 !important;
	}
	.formModel_form :deep(.el-form-item__content) {
		width: calc(100% - 92px) !important;
	}
	.formModel_form :deep(.list_inp),
	.formModel_form :deep(.list_sel) {
		width: 100% !important;
		border: 1px solid #d7e5e1 !important;
		border-radius: 10px !important;
		background: #f9fcfb !important;
		padding: 0 10px !important;
	}
	.formModel_form :deep(.list_inp .el-input__wrapper),
	.formModel_form :deep(.list_sel .el-input__wrapper),
	.formModel_form :deep(.list_sel .el-select__wrapper) {
		box-shadow: none !important;
		background: transparent !important;
	}
	.formModel_form :deep(.list_editor) {
		border: 1px solid #d7e5e1 !important;
		border-radius: 10px !important;
		background: #ffffff !important;
	}
	.detail_right_panel :deep(.w-e-text-container) {
		height: 420px !important;
	}

	.goods-comment-panel {
		border: 1px solid #d8e8e3 !important;
		border-radius: 14px !important;
		background: #ffffff !important;
		padding: 14px 14px 12px !important;
	}
	.comment-head {
		color: #20483f;
		font-weight: 700;
		font-size: 15px;
	}
	.comment-list {
		max-height: 220px;
	}
	.comment-item {
		border-bottom: 1px dashed #dbe7e3;
	}
	.comment-user {
		color: #2f554c;
	}
	.comment-content {
		color: #3a4f49;
	}
	.comment-actions :deep(.el-button--primary) {
		border-color: #0f766e !important;
		background: #0f766e !important;
	}

	.formModel_btn_box {
		gap: 10px;
	}
	.formModel_btn_box :deep(.el-button) {
		margin: 0 !important;
		border-radius: 10px !important;
		min-width: 110px;
		height: 38px;
		font-weight: 700;
	}
	.formModel_btn_box .formModel_cancel {
		border: 1px solid #b8c8c3 !important;
		color: #35524b !important;
		background: #ffffff !important;
	}
	.formModel_btn_box .formModel_confirm {
		border: 1px solid #0f766e !important;
		background: #0f766e !important;
		color: #ffffff !important;
	}
	.formModel_btn_box :deep(.el-button--warning) {
		border: 1px solid #c6922a !important;
		background: #fff8ea !important;
		color: #9c6a09 !important;
	}
	.formModel_btn_box :deep(.el-button--primary) {
		border: 1px solid #0f766e !important;
		background: #0f766e !important;
		color: #fff !important;
	}
	.formModel_btn_box :deep(.el-button--success) {
		border: 1px solid #0a8f7f !important;
		background: #11a995 !important;
		color: #fff !important;
	}

	@media (max-width: 1200px) {
		.formModel_form.is-info-layout {
			grid-template-columns: 1fr;
		}
		.formModel_form.is-info-layout .goods-main-row,
		.formModel_form.is-info-layout .detail_right_panel {
			grid-column: 1;
			grid-row: auto;
		}
		.detail_right_panel :deep(.w-e-text-container) {
			height: 280px !important;
		}
	}
</style>

