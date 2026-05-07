<template>
	<div>
		<div class="app-contain">
			<div class="list_search_view">
				<el-form :model="searchQuery" class="search_form">
					<div class="search_view">
						<div class="search_label">账号：</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.zhanghao" placeholder="账号" clearable />
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">店铺名称：</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.dianpumingcheng" placeholder="店铺名称" clearable />
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">审核状态：</div>
						<div class="search_box">
							<el-select class="search_inp" v-model="searchQuery.shenheStatus" placeholder="审核状态" clearable>
								<el-option label="待审核" value="待审核" />
								<el-option label="已通过" value="已通过" />
								<el-option label="已驳回" value="已驳回" />
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">账号状态：</div>
						<div class="search_box">
							<el-select class="search_inp" v-model="searchQuery.status" placeholder="账号状态" clearable>
								<el-option label="正常" value="正常" />
								<el-option label="禁用" value="禁用" />
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick" size="small">搜索</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button type="success" @click="addClick" v-if="btnAuth('shangjia','新增')">新增</el-button>
					<el-button type="info" :disabled="selRows.length !== 1" @click="infoClick(null)" v-if="btnAuth('shangjia','查看')">详情</el-button>
				</div>
			</div>

			<el-table
				v-loading="listLoading"
				border
				:stripe="true"
				@selection-change="handleSelectionChange"
				ref="table"
				v-if="btnAuth('shangjia','查看')"
				:data="list"
				@row-click="listChange">
				<el-table-column type="selection" width="55" align="left" header-align="left" />
				<el-table-column label="序号" width="70" align="left" header-align="left">
					<template #default="scope">{{ scope.$index + 1 }}</template>
				</el-table-column>
				<el-table-column prop="zhanghao" label="账号" align="left" header-align="left" sortable />
				<el-table-column prop="shangjiaxingming" label="商家姓名" align="left" header-align="left" sortable />
				<el-table-column prop="dianpumingcheng" label="店铺名称" align="left" header-align="left" sortable />
				<el-table-column prop="shouji" label="手机" align="left" header-align="left" sortable />
				<el-table-column label="头像" width="90" align="left" header-align="left">
					<template #default="scope">
						<div v-if="scope.row.touxiang">
							<el-image preview-teleported
								:preview-src-list="[scope.row.touxiang.substring(0,4)==='http' ? scope.row.touxiang.split(',')[0] : $config.url+scope.row.touxiang.split(',')[0]]"
								:src="scope.row.touxiang.substring(0,4)==='http' ? scope.row.touxiang.split(',')[0] : $config.url+scope.row.touxiang.split(',')[0]"
								style="width:60px;height:60px;border-radius:8px;object-fit:cover" />
						</div>
						<div v-else style="color:var(--app-text-muted);font-size:13px">无图片</div>
					</template>
				</el-table-column>
				<el-table-column prop="shenheStatus" label="审核状态" width="110" align="left" header-align="left">
					<template #default="scope">
						<el-tag :type="shenheTagType(scope.row.shenheStatus)">
							{{ scope.row.shenheStatus || '待审核' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="status" label="账号状态" width="100" align="left" header-align="left">
					<template #default="scope">
						<el-tag :type="scope.row.status === '禁用' ? 'danger' : 'success'">
							{{ scope.row.status || '正常' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="creditScore" label="信用分" width="90" align="left" header-align="left" sortable />
				<el-table-column label="操作" width="320" align="left" header-align="left">
					<template #default="scope">
						<el-button type="info" size="small" @click="infoClick(scope.row.id)" v-if="btnAuth('shangjia','查看')">详情</el-button>
						<el-button type="primary" size="small" @click="formRef.init(scope.row.id, 'edit')" v-if="btnAuth('shangjia','修改')">修改</el-button>
						<el-button type="danger" size="small" @click="delClick(scope.row.id)" v-if="btnAuth('shangjia','删除')">删除</el-button>
						<el-button type="success" size="small" @click="approveClick(scope.row, '已通过')"
							v-if="(scope.row.shenheStatus||'待审核')==='待审核'">通过</el-button>
						<el-button type="warning" size="small" @click="rejectClick(scope.row)"
							v-if="(scope.row.shenheStatus||'待审核')==='待审核'">驳回</el-button>
						<el-button type="warning" size="small" @click="toggleBan(scope.row, true)"
							v-if="(scope.row.status||'正常')!=='禁用'">封禁</el-button>
						<el-button type="success" size="small" @click="toggleBan(scope.row, false)"
							v-if="(scope.row.status||'正常')==='禁用'">解封</el-button>
					</template>
				</el-table-column>
			</el-table>

			<el-pagination
				background
				layout="prev,pager,next"
				:total="total"
				:page-size="listQuery.limit"
				prev-text="上一页"
				next-text="下一页"
				:hide-on-single-page="false"
				style="margin:20px 0 0;text-align:right"
				@current-change="currentChange"
				@prev-click="prevClick"
				@next-click="nextClick" />
		</div>
		<formModel ref="formRef" @formModelChange="formModelChange" />
	</div>
</template>

<script setup>
	import { ref, getCurrentInstance, nextTick } from 'vue'
	import { ElMessageBox, ElInput } from 'element-plus'
	const context = getCurrentInstance()?.appContext.config.globalProperties
	import formModel from './formModel.vue'

	const tableName = 'shangjia'
	const formName = '商家'

	const list = ref([])
	const table = ref(null)
	const listLoading = ref(false)
	const total = ref(0)
	const selRows = ref([])
	const formRef = ref(null)

	const listQuery = ref({ page: 1, limit: 20, sort: 'id', order: 'desc' })
	const searchQuery = ref({ zhanghao: '', dianpumingcheng: '', shenheStatus: '', status: '' })

	const shenheTagType = (s) => {
		if (s === '已通过') return 'success'
		if (s === '已驳回') return 'danger'
		return 'warning'
	}

	const getList = () => {
		listLoading.value = true
		const params = { ...listQuery.value }
		if (searchQuery.value.zhanghao) params.zhanghao = '%' + searchQuery.value.zhanghao + '%'
		if (searchQuery.value.dianpumingcheng) params.dianpumingcheng = '%' + searchQuery.value.dianpumingcheng + '%'
		if (searchQuery.value.shenheStatus) params.shenheStatus = searchQuery.value.shenheStatus
		if (searchQuery.value.status) params.status = searchQuery.value.status

		context?.$http({ url: `${tableName}/page`, method: 'get', params }).then(res => {
			listLoading.value = false
			list.value = res.data.data.list
			total.value = Number(res.data.data.total)
		}).catch(() => { listLoading.value = false })
	}

	const listChange = (row) => {
		nextTick(() => {
			table.value.clearSelection()
			table.value.toggleRowSelection(row)
		})
	}
	const handleSelectionChange = (e) => { selRows.value = e }

	const searchClick = () => { listQuery.value.page = 1; getList() }
	const currentChange = (page) => { listQuery.value.page = page; getList() }
	const prevClick = () => { listQuery.value.page--; getList() }
	const nextClick = () => { listQuery.value.page++; getList() }

	const btnAuth = (e, a) => context?.$toolUtil.isAuth(e, a)

	const formModelChange = () => { searchClick() }
	const addClick = () => { formRef.value.init() }
	const editClick = () => { if (selRows.value.length) formRef.value.init(selRows.value[0].id, 'edit') }
	const infoClick = (id) => {
		if (id) formRef.value.init(id, 'info')
		else if (selRows.value.length) formRef.value.init(selRows.value[0].id, 'info')
	}

	const delClick = (id) => {
		const ids = id ? [id] : selRows.value.map(r => r.id)
		if (!ids.length) return
		ElMessageBox.confirm(`是否删除选中${formName}？`, '提示', { confirmButtonText: '是', cancelButtonText: '否', type: 'warning' })
			.then(() => {
				context?.$http({ url: `${tableName}/delete`, method: 'post', data: ids })
					.then(() => context?.$toolUtil.message('删除成功', 'success', () => getList()))
			})
	}

	const approveClick = (row, shenheStatus) => {
		ElMessageBox.confirm(`确认审核通过商家「${row.dianpumingcheng || row.zhanghao}」？`, '审核确认', {
			confirmButtonText: '通过', cancelButtonText: '取消', type: 'success'
		}).then(() => {
			context?.$http({ url: `${tableName}/update`, method: 'post', data: { ...row, shenheStatus } })
				.then(() => context?.$toolUtil.message('审核已通过', 'success', () => getList()))
		})
	}

	const rejectClick = (row) => {
		let remark = ''
		ElMessageBox({
			title: '驳回审核',
			message: (() => {
				const div = document.createElement('div')
				div.innerHTML = '<p style="margin:0 0 10px">请输入驳回原因：</p>'
				const input = document.createElement('input')
				input.className = 'el-input__inner'
				input.style.cssText = 'width:100%;height:36px;padding:0 12px;border:2px solid #bfdbfe;border-radius:8px;outline:none;font-size:14px'
				input.placeholder = '请填写驳回理由（必填）'
				input.oninput = (e) => { remark = e.target.value }
				div.appendChild(input)
				return div
			})(),
			showCancelButton: true, confirmButtonText: '确认驳回', cancelButtonText: '取消', type: 'warning',
			beforeClose: (action, instance, done) => {
				if (action === 'confirm' && !remark.trim()) {
					instance.confirmButtonLoading = false
					context?.$toolUtil.message('请填写驳回原因', 'error')
					return
				}
				done()
			}
		}).then(() => {
			context?.$http({
				url: `${tableName}/update`, method: 'post',
				data: { ...row, shenheStatus: '已驳回', shenheRemark: remark }
			}).then(() => context?.$toolUtil.message('已驳回', 'warning', () => getList()))
		}).catch(() => {})
	}

	const toggleBan = (row, ban) => {
		ElMessageBox.confirm(`确认${ban ? '封禁' : '解封'}商家「${row.dianpumingcheng || row.zhanghao}」？`, '提示', {
			confirmButtonText: '是', cancelButtonText: '否', type: 'warning'
		}).then(() => {
			context?.$http({ url: `${tableName}/update`, method: 'post', data: { ...row, status: ban ? '禁用' : '正常' } })
				.then(() => context?.$toolUtil.message(`${ban ? '封禁' : '解封'}成功`, 'success', () => getList()))
		})
	}

	getList()
</script>
