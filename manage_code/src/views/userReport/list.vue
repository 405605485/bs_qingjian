<template>
	<div class="app-contain report_page">
		<div class="page_form_header">
			<div class="page_form_badge">🚨 举报管理</div>
			<h2 class="page_form_title">举报管理</h2>
			<p class="page_form_desc">管理员统一处理用户举报，联动信用分与消息通知。</p>
		</div>

		<div class="toolbar">
			<el-select v-model="query.status" placeholder="处理状态" clearable class="toolbar_item">
				<el-option label="全部" value=""></el-option>
				<el-option label="待处理" value="待处理"></el-option>
				<el-option label="处理中" value="处理中"></el-option>
				<el-option label="已成立" value="已成立"></el-option>
				<el-option label="已驳回" value="已驳回"></el-option>
			</el-select>
			<el-input v-model="query.reason" placeholder="举报原因关键字" clearable class="toolbar_item input_item" />
			<el-button type="primary" @click="searchClick">查询</el-button>
		</div>

		<el-table :data="list" border :stripe="true" v-loading="loading" @row-click="openDetail">
			<el-table-column prop="id" label="ID" width="88" />
			<el-table-column prop="reporterName" label="举报人" width="140" />
			<el-table-column prop="reportedName" label="被举报人" width="140" />
			<el-table-column prop="reason" label="举报原因" min-width="180" />
			<el-table-column prop="status" label="状态" width="120">
				<template #default="scope">
					<el-tag :type="tagType(scope.row.status)">{{ scope.row.status }}</el-tag>
				</template>
			</el-table-column>
			<el-table-column prop="result" label="处理结论" min-width="200" show-overflow-tooltip />
			<el-table-column prop="addtime" label="提交时间" width="180" />
			<el-table-column prop="handleTime" label="处理时间" width="180" />
			<el-table-column label="操作" width="280" fixed="right">
				<template #default="scope">
					<el-button size="small" type="primary" plain @click.stop="openDetail(scope.row)">详情</el-button>
					<el-button size="small" type="success" plain @click.stop="goOrder(scope.row)" :disabled="!scope.row.orderId">查看订单</el-button>
					<el-button
						size="small"
						type="warning"
						plain
						:disabled="['已成立','已驳回'].includes(scope.row.status)"
						@click.stop="openHandle(scope.row)"
					>
						处理
					</el-button>
				</template>
			</el-table-column>
		</el-table>

		<el-pagination
			background
			layout="prev, pager, next"
			:total="total"
			:page-size="query.limit"
			:current-page="query.page"
			style="margin-top: 16px; justify-content: center"
			@current-change="currentChange"
		/>

		<el-dialog v-model="detailVisible" title="举报详情" width="760px">
			<div v-if="current" class="detail_grid">
				<div><span class="label">举报人：</span>{{ current.reporterName || '-' }}</div>
				<div><span class="label">被举报人：</span>{{ current.reportedName || '-' }}</div>
				<div><span class="label">状态：</span>{{ current.status || '-' }}</div>
				<div><span class="label">提交时间：</span>{{ current.addtime || '-' }}</div>
				<div><span class="label">关联订单：</span>{{ current.orderId || '-' }}</div>
				<div><span class="label">关联商品：</span>{{ current.goodsId || '-' }}</div>
				<div class="full"><span class="label">举报原因：</span>{{ current.reason || '-' }}</div>
				<div class="full"><span class="label">详细描述：</span>{{ current.description || '-' }}</div>
				<div class="full"><span class="label">证据链接：</span>{{ current.evidenceUrls || '-' }}</div>
				<div class="full"><span class="label">处理结论：</span>{{ current.result || '-' }}</div>
				<div class="full"><span class="label">处理备注：</span>{{ current.handleRemark || '-' }}</div>
			</div>
		</el-dialog>

		<el-dialog v-model="handleVisible" title="处理举报" width="760px">
			<el-form :model="handleForm" label-width="110px">
				<el-form-item label="处理状态">
					<el-select v-model="handleForm.status" placeholder="请选择状态">
						<el-option label="处理中" value="处理中" />
						<el-option label="已成立" value="已成立" />
						<el-option label="已驳回" value="已驳回" />
					</el-select>
				</el-form-item>
				<el-form-item label="处理结论">
					<el-input v-model="handleForm.result" type="textarea" :rows="3" placeholder="请输入处理结论" />
				</el-form-item>
				<el-form-item label="处理备注">
					<el-input v-model="handleForm.handleRemark" type="textarea" :rows="3" placeholder="请输入处理备注" />
				</el-form-item>
				<template v-if="handleForm.status === '已成立'">
					<el-form-item label="信用分调整">
						<el-input-number v-model="handleForm.creditPenalty" :step="1" :max="0" :min="-50" />
					</el-form-item>
					<el-form-item label="违规次数+">
						<el-input-number v-model="handleForm.violationDelta" :step="1" :min="0" :max="20" />
					</el-form-item>
					<el-form-item label="被举报次数+">
						<el-input-number v-model="handleForm.reportDelta" :step="1" :min="0" :max="20" />
					</el-form-item>
				</template>
			</el-form>
			<template #footer>
				<el-button @click="handleVisible = false">取消</el-button>
				<el-button type="primary" @click="submitHandle">提交处理</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script setup>
import { getCurrentInstance, ref } from 'vue'
import { useRouter } from 'vue-router'
const context = getCurrentInstance()?.appContext.config.globalProperties
const router = useRouter()

const query = ref({ page: 1, limit: 10, status: '', reason: '' })
const list = ref([])
const total = ref(0)
const loading = ref(false)
const detailVisible = ref(false)
const handleVisible = ref(false)
const current = ref(null)
const handleForm = ref({ id: null, status: '处理中', result: '', handleRemark: '', creditPenalty: -8, violationDelta: 1, reportDelta: 1 })

const tagType = (status) => {
	if (status === '已成立') return 'danger'
	if (status === '已驳回') return 'info'
	if (status === '处理中') return 'warning'
	return 'success'
}

const getList = () => {
	loading.value = true
	context?.$http({
		url: 'userReport/page',
		method: 'get',
		params: {
			page: query.value.page,
			limit: query.value.limit,
			status: query.value.status || undefined,
			reason: query.value.reason ? `%${query.value.reason}%` : undefined,
			sort: 'id',
			order: 'desc'
		}
	}).then((res) => {
		const data = res?.data?.data || {}
		list.value = data.list || []
		total.value = Number(data.total || 0)
	}).finally(() => {
		loading.value = false
	})
}

const searchClick = () => {
	query.value.page = 1
	getList()
}

const currentChange = (page) => {
	query.value.page = page
	getList()
}

const openDetail = (row) => {
	if (!row?.id) return
	context?.$http({ url: `userReport/info/${row.id}`, method: 'get' }).then((res) => {
		current.value = res?.data?.data || row
		detailVisible.value = true
	})
}

const openHandle = (row) => {
	handleForm.value = {
		id: row.id,
		status: row.status === '待处理' ? '处理中' : row.status,
		result: row.result || '',
		handleRemark: row.handleRemark || '',
		creditPenalty: -8,
		violationDelta: 1,
		reportDelta: 1
	}
	handleVisible.value = true
}

const goOrder = (row) => {
	if (!row?.orderId) return
	router.push(`/orders?id=${encodeURIComponent(row.orderId)}`)
}

const submitHandle = () => {
	if (!handleForm.value.id) return
	context?.$http({
		url: 'userReport/handle',
		method: 'post',
		data: handleForm.value
	}).then(() => {
		context?.$toolUtil.message('处理成功', 'success', () => {
			handleVisible.value = false
			getList()
		})
	})
}

getList()
</script>

<style lang="scss" scoped>
.report_page {
	.page_form_header { padding: 4px 0 18px; }
	.page_form_badge {
		display: inline-flex; padding: 7px 14px; border-radius: var(--app-radius-pill);
		background: var(--app-gradient-soft); color: #1d4ed8;
		font-size: 12px; font-weight: 700;
	}
	.page_form_title { margin: 14px 0 8px; color: var(--app-text-main); font-size: 28px; font-weight: 800; }
	.page_form_desc { margin: 0; color: var(--app-text-muted); font-size: 14px; line-height: 1.8; }
	.toolbar { display: flex; gap: 10px; align-items: center; margin: 0 0 16px; flex-wrap: wrap; }
	.toolbar_item { width: 180px; }
	.input_item { width: 240px; }
	.detail_grid {
		display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px 20px; color: var(--app-text-regular);
		.label { color: var(--app-text-main); font-weight: 700; }
		.full { grid-column: 1 / -1; }
	}
}
</style>
