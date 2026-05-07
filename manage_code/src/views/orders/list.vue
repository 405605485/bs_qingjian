<template>
	<div>
		<div class="app-contain orders-page">
			<el-tabs v-model="orderStatus" type="card" class="demo-tabs" @tab-change="getList">
				<el-tab-pane label="全部" :name="''" />
				<el-tab-pane v-for="s in tabs" :key="s" :label="s" :name="s" v-if="btnAuth(`orders/${s}`,'查看')" />
			</el-tabs>

			<div class="list_search_view">
				<el-form :model="searchQuery" class="search_form">
					<div class="search_view">
						<div class="search_label">订单编号：</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.orderid" placeholder="子订单编号" clearable />
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">批次号：</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.checkoutNo" placeholder="结算批次号" clearable />
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" size="small" @click="searchClick">搜索</el-button>
					</div>
				</el-form>
				<div class="btn_view" v-if="!isBuyer">
					<el-button type="success" @click="formRef?.init()" v-if="btnAuth('orders','新增')">新增</el-button>
					<el-button type="primary" :disabled="selRows.length!==1" @click="formRef?.init(selRows[0].id,'edit')" v-if="btnAuth(authKey,'修改')">修改</el-button>
					<el-button type="danger" :disabled="!selRows.length" @click="delClick" v-if="btnAuth(authKey,'删除')">删除</el-button>
				</div>
			</div>

			<div v-if="isBuyer && btnAuth(authKey,'查看')" class="buyer_order_layout" v-loading="listLoading">
				<aside class="batch_sidebar">
					<div class="batch_sidebar_title">批次目录</div>
					<div
						class="batch_nav_item all"
						:class="{ active: selectedBatchNo === '' }"
						@click="selectBatch('')">
						<div class="batch_nav_main">
							<span>全部批次</span>
							<strong>{{ list.length }}</strong>
						</div>
						<div class="batch_nav_meta">当前筛选结果</div>
					</div>
					<div
						v-for="batch in buyerBatches"
						:key="batch.checkoutNo"
						class="batch_nav_item"
						:class="{ active: selectedBatchNo === batch.checkoutNo }"
						@click="selectBatch(batch.checkoutNo)">
						<div class="batch_nav_main">
							<span>{{ batch.checkoutNo }}</span>
							<strong>{{ batch.items.length }}</strong>
						</div>
						<div class="batch_nav_meta">¥ {{ formatMoney(batchTotal(batch.items)) }} · {{ batchStatus(batch.items) }}</div>
						<div class="batch_nav_code">核销码：{{ batchCode(batch.items) }}</div>
					</div>
					<el-empty v-if="!buyerBatches.length" description="暂无批次" :image-size="80" />
				</aside>

				<section class="batch_table_panel">
					<div class="batch_table_head">
						<div>
							<div class="panel_title">{{ currentBuyerBatchTitle }}</div>
							<div class="panel_meta">共 {{ buyerDisplayList.length }} 条子订单 · 合计 ¥ {{ formatMoney(batchTotal(buyerDisplayList)) }}</div>
						</div>
						<div class="batch_side">
							<el-tag v-if="buyerDisplayList.length" :type="batchTagType(batchStatus(buyerDisplayList))">{{ batchStatus(buyerDisplayList) }}</el-tag>
							<div v-if="selectedBatchNo" class="pickup_code">核销码：{{ batchCode(buyerDisplayList) }}</div>
						</div>
					</div>
					<div class="buyer_order_items">
						<el-empty v-if="!buyerDisplayList.length" description="暂无订单" />
						<div v-for="item in buyerDisplayList" :key="item.id" class="batch_item">
							<el-image
								v-if="item.picture"
								class="item_pic"
								:src="imgUrl(item.picture)"
								fit="cover"
								preview-teleported
								:preview-src-list="[imgUrl(item.picture)]"
							/>
							<div v-else class="item_pic item_pic_empty">无图</div>
							<div class="item_info">
								<div class="item_title">{{ item.goodname || '-' }}</div>
								<div class="item_desc">商家：{{ item.zhanghao || '-' }} · 数量：{{ item.buynumber || 1 }}</div>
								<div class="item_desc">子订单：{{ item.orderid || item.id }}</div>
							</div>
							<div class="item_amount">¥ {{ formatMoney(item.discounttotal || item.total || 0) }}</div>
							<el-tag class="item_status" :type="statusTagType(item.status)">{{ item.status || '-' }}</el-tag>
							<div class="item_actions">
								<el-button v-if="canPay(item)" type="success" size="small" @click="payOrder(item)">余额支付</el-button>
								<el-button v-if="canCancel(item)" type="danger" plain size="small" @click="cancelOrder(item)">取消</el-button>
								<el-button type="info" plain size="small" @click="showLogs(item)">日志</el-button>
							</div>
						</div>
					</div>
				</section>
			</div>

			<div v-if="!isBuyer && btnAuth(authKey,'查看')" class="seller_order_layout" v-loading="listLoading">
				<aside class="batch_sidebar">
					<div class="batch_sidebar_title">批次目录</div>
					<div
						class="batch_nav_item all"
						:class="{ active: selectedBatchNo === '' }"
						@click="selectBatch('')">
						<div class="batch_nav_main">
							<span>全部批次</span>
							<strong>{{ list.length }}</strong>
						</div>
						<div class="batch_nav_meta">当前筛选结果</div>
					</div>
					<div
						v-for="batch in sellerBatches"
						:key="batch.checkoutNo"
						class="batch_nav_item"
						:class="{ active: selectedBatchNo === batch.checkoutNo }"
						@click="selectBatch(batch.checkoutNo)">
						<div class="batch_nav_main">
							<span>{{ batch.checkoutNo }}</span>
							<strong>{{ batch.items.length }}</strong>
						</div>
						<div class="batch_nav_meta">¥ {{ formatMoney(batchTotal(batch.items)) }} · {{ batchStatus(batch.items) }}</div>
						<div class="batch_nav_code">核销码：{{ batchCode(batch.items) }}</div>
					</div>
					<el-empty v-if="!sellerBatches.length" description="暂无批次" :image-size="80" />
				</aside>

				<section class="batch_table_panel">
					<div class="batch_table_head">
						<div>
							<div class="panel_title">{{ currentBatchTitle }}</div>
							<div class="panel_meta">共 {{ sellerDisplayList.length }} 条子订单</div>
						</div>
						<el-tag v-if="selectedBatchNo" :type="batchTagType(batchStatus(sellerDisplayList))">{{ batchStatus(sellerDisplayList) }}</el-tag>
					</div>
					<el-table
						border
						:stripe="true"
						ref="table"
						:data="sellerDisplayList"
						@selection-change="e=>selRows=e"
						@row-click="rowClick">
						<el-table-column type="selection" width="55" />
						<el-table-column label="序号" width="70"><template #default="s">{{ s.$index+1 }}</template></el-table-column>
						<el-table-column prop="checkoutNo" label="批次号" min-width="170" />
						<el-table-column prop="orderid" label="子订单编号" min-width="160" />
						<el-table-column prop="goodname" label="商品名称" min-width="140" />
						<el-table-column prop="zhanghao" label="商户名称" min-width="120" />
						<el-table-column prop="total" label="总价" />
						<el-table-column prop="pickupCode" label="核销码" min-width="150" />
						<el-table-column prop="status" label="订单状态" />
						<el-table-column label="取消原因" min-width="140">
							<template #default="s">{{ s.row.closeReason||s.row.close_reason||'-' }}</template>
						</el-table-column>
						<el-table-column prop="addtime" label="下单时间" min-width="170" />
						<el-table-column label="操作" width="520">
							<template #default="s">
								<el-button v-if="canPay(s.row)" type="success" @click="payOrder(s.row)">余额支付</el-button>
								<el-button v-if="btnAuth(rowKey(s.row),'物流')" type="warning" @click="formRef?.init(s.row.id,'logistics','',s.row)">物流</el-button>
								<el-button v-if="btnAuth(rowKey(s.row),'发货')" type="warning" @click="updateStatus(s.row,'已发货','已发货')">发货</el-button>
								<el-button v-if="btnAuth(rowKey(s.row),'确认收货')" type="warning" @click="updateStatus(s.row,'已完成','订单完成')">确认收货</el-button>
								<el-button v-if="canCancel(s.row)" type="danger" plain @click="cancelOrder(s.row)">取消订单</el-button>
								<el-button type="info" plain @click="showLogs(s.row)">状态日志</el-button>
								<el-button v-if="btnAuth(rowKey(s.row),'生成核销码')" type="primary" @click="createPickupCode(s.row)">生成核销码</el-button>
								<el-button v-if="btnAuth(rowKey(s.row),'核销完成')" type="success" @click="verifyPickupCode(s.row)">核销完成</el-button>
							</template>
						</el-table-column>
					</el-table>
				</section>
			</div>

			<el-pagination
				background
				:layout="layouts.join(',')"
				:total="total"
				:page-size="listQuery.limit"
				prev-text="上一页"
				next-text="下一页"
				:hide-on-single-page="false"
				style="margin-top: 20px"
				@size-change="s=>{listQuery.limit=s;getList()}"
				@current-change="p=>{listQuery.page=p;getList()}"
				@prev-click="()=>{listQuery.page--;getList()}"
				@next-click="()=>{listQuery.page++;getList()}" />
		</div>
		<formModel ref="formRef" @formModelChange="getList" />
		<el-dialog v-model="logDialogVisible" title="订单状态日志" width="760px">
			<el-timeline v-if="statusLogs.length">
				<el-timeline-item v-for="i in statusLogs" :key="i.id" :timestamp="i.addtime">
					<div class="log_title">{{ i.fromStatus||'初始' }} → {{ i.toStatus }}</div>
					<div class="log_desc">操作账号：{{ getOperatorAccount(i) }}</div>
					<div class="log_desc">备注：{{ i.remark||'-' }}</div>
				</el-timeline-item>
			</el-timeline>
			<el-empty v-else description="暂无状态日志" />
		</el-dialog>
	</div>
</template>

<script setup>
import { computed, getCurrentInstance, nextTick, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import formModel from './formModel.vue'

const context = getCurrentInstance()?.appContext.config.globalProperties
const route = useRoute()
const role = ref(context?.$toolUtil?.storageGet('role') || '')
const tabs = ['未支付','拼团中','已支付','已发货','待核销','已完成','已退款','已取消']
const table = ref()
const formRef = ref()
const list = ref([])
const selRows = ref([])
const listLoading = ref(false)
const total = ref(0)
const orderStatus = ref('')
const logDialogVisible = ref(false)
const statusLogs = ref([])
const selectedBatchNo = ref('')
const searchQuery = ref({ orderid: '', checkoutNo: '', id: '' })
const listQuery = ref({ page: 1, limit: 20, sort: 'id', order: 'desc' })
const layouts = ref(['prev','pager','next'])
const trans = {
	'未支付': ['已支付','已取消'],
	'拼团中': ['已支付','已取消'],
	'已支付': ['已发货','待核销','已退款','已取消'],
	'已发货': ['待核销','已完成','已退款'],
	'待核销': ['已完成','已退款','已取消'],
	'已完成': [],
	'已退款': [],
	'已取消': []
}

const isBuyer = computed(() => role.value === '用户')
const authKey = computed(() => `orders${orderStatus.value ? '/' + orderStatus.value : ''}`)
const btnAuth = (e, a) => context?.$toolUtil.isAuth(e, a)
const rowKey = r => `orders${r?.status ? '/' + r.status : ''}`
const canCancel = r => !!r && ['未支付','拼团中','已支付','待核销'].includes(r.status)
const canTransit = (a, b) => (trans[a] || []).includes(b)
const canPay = row => role.value === '用户' && row?.status === '未支付'
const isDialogCancel = err => err === 'cancel' || err === 'close' || err?.action === 'cancel' || err?.action === 'close'
const swallowActionError = err => {
	if (isDialogCancel(err)) return
	// 接口错误提示已由全局 http 拦截器处理，这里只兜底，避免未捕获 Promise
}
const normalizeAccount = value => {
	const text = String(value ?? '').trim()
	if (!text) return ''
	if (/^(\?+|？+)$/.test(text)) return ''
	if (['用户', '管理员', '商家', 'seller', 'buyer', 'admin'].includes(text.toLowerCase?.() ? text.toLowerCase() : text)) return ''
	return text
}
const getOperatorAccount = log => {
	const fromLog = normalizeAccount(
		log?.operatorAccount
		|| log?.operatorName
		|| log?.operatorUsername
		|| log?.operatorLogin
		|| log?.operatorRole
	)
	if (fromLog) return fromLog
	return '-'
}

const buyerBatches = computed(() => {
	const map = new Map()
	for (const item of list.value || []) {
		const key = batchKey(item)
		if (!map.has(key)) map.set(key, { checkoutNo: key, items: [] })
		map.get(key).items.push(item)
	}
	return Array.from(map.values())
})
const buyerDisplayList = computed(() => {
	if (!selectedBatchNo.value) return list.value || []
	return (list.value || []).filter(item => batchKey(item) === selectedBatchNo.value)
})
const currentBuyerBatchTitle = computed(() => {
	return selectedBatchNo.value ? `批次：${selectedBatchNo.value}` : '全部批次'
})
const sellerBatches = computed(() => {
	const map = new Map()
	for (const item of list.value || []) {
		const key = batchKey(item)
		if (!map.has(key)) map.set(key, { checkoutNo: key, items: [] })
		map.get(key).items.push(item)
	}
	return Array.from(map.values()).sort((a, b) => {
		const at = new Date(a.items[0]?.addtime || 0).getTime()
		const bt = new Date(b.items[0]?.addtime || 0).getTime()
		return bt - at
	})
})
const sellerDisplayList = computed(() => {
	if (!selectedBatchNo.value) return list.value || []
	return (list.value || []).filter(item => batchKey(item) === selectedBatchNo.value)
})
const currentBatchTitle = computed(() => {
	return selectedBatchNo.value ? `批次：${selectedBatchNo.value}` : '全部批次'
})

const formatMoney = value => Number(value || 0).toFixed(2)
const batchKey = item => item?.checkoutNo || item?.checkout_no || item?.orderid || String(item?.id || '')
const batchTotal = rows => rows.reduce((sum, item) => sum + Number(item.discounttotal || item.total || 0), 0)
const batchCode = rows => rows.find(i => i.pickupCode || i.pickup_code)?.pickupCode || rows.find(i => i.pickup_code)?.pickup_code || '-'
const batchStatus = rows => {
	const statuses = rows.map(i => i.status || '')
	if (statuses.length && statuses.every(s => s === '已完成')) return '已完成'
	if (statuses.some(s => s === '已完成')) return '部分完成'
	if (statuses.some(s => s === '已取消')) return '部分取消'
	if (statuses.some(s => s === '待核销')) return '待核销'
	if (statuses.some(s => s === '未支付')) return '待支付'
	return statuses[0] || '-'
}
const batchTagType = status => {
	if (status === '已完成') return 'success'
	if (status === '待核销' || status === '部分完成') return 'warning'
	if (status === '部分取消' || status === '待支付') return 'danger'
	return 'info'
}
const statusTagType = status => {
	if (status === '已完成') return 'success'
	if (status === '待核销' || status === '已支付') return 'warning'
	if (status === '已取消' || status === '已退款') return 'danger'
	return 'info'
}
const imgUrl = pic => {
	const first = String(pic || '').split(',')[0]
	return first.startsWith('http') ? first : context?.$config?.url + first
}
const selectBatch = batchNo => {
	selectedBatchNo.value = batchNo
	selRows.value = []
	nextTick(() => table.value?.clearSelection?.())
}

const payOrder = row => {
	if (!row?.id) return
	ElMessageBox.confirm('确定使用余额支付该订单？','提示',{confirmButtonText:'是',cancelButtonText:'否',type:'warning'})
		.then(() => context?.$http({url:`orders/pay/${row.id}`,method:'post'}))
		.then(res => {
			const code = res?.data?.data?.pickupCode
			const paid = res?.data?.data?.paidAmount
			const msg = code ? `支付成功，取货核销码：${code}` : '支付成功'
			context?.$toolUtil.message(paid ? `${msg}（扣减：${paid}）` : msg, 'success', () => getList())
		})
		.catch(swallowActionError)
}
const rowClick = r => nextTick(() => {
	table.value?.clearSelection()
	table.value?.toggleRowSelection(r)
})
const getList = () => {
	listLoading.value = true
	const params = { ...listQuery.value, sort: 'id', order: 'desc' }
	if (orderStatus.value) params.status = orderStatus.value
	if (searchQuery.value.orderid) params.orderid = `%${searchQuery.value.orderid}%`
	if (searchQuery.value.checkoutNo) params.checkoutNo = `%${searchQuery.value.checkoutNo}%`
	if (searchQuery.value.id) params.id = searchQuery.value.id
	context?.$http({url:'orders/page',method:'get',params}).then(res => {
		const rows = res?.data?.data?.list || []
		list.value = rows
		total.value = Number(res?.data?.data?.total || 0)
		if (!isBuyer.value && selectedBatchNo.value && !rows.some(item => batchKey(item) === selectedBatchNo.value)) {
			selectedBatchNo.value = ''
		}
	}).catch(() => {
		list.value = []
		total.value = 0
	}).finally(() => listLoading.value = false)
}
const searchClick = () => {
	listQuery.value.page = 1
	getList()
}
const delClick = () => {
	const ids = selRows.value.map(i => i.id)
	if (!ids.length) return
	ElMessageBox.confirm('是否删除选中商品订单','提示',{confirmButtonText:'是',cancelButtonText:'否',type:'warning'})
		.then(() => context?.$http({url:'orders/delete',method:'post',data:ids})
			.then(() => context?.$toolUtil.message('删除成功','success',() => getList())))
		.catch(swallowActionError)
}
const updateStatus = (row, to, msg) => {
	if (!canTransit(row.status, to)) return context?.$toolUtil.message(`订单状态为${row.status}，不可操作`, 'error')
	ElMessageBox.confirm(`确定执行${msg}？`, '提示', {confirmButtonText:'是',cancelButtonText:'否',type:'warning'})
		.then(() => context?.$http({url:'orders/update',method:'post',data:{...row,status:to}})
			.then(() => context?.$toolUtil.message(msg,'success',() => getList())))
		.catch(swallowActionError)
}
const createPickupCode = row => {
	if (!canTransit(row.status, '待核销')) return context?.$toolUtil.message(`订单状态为${row.status}，不可生成核销码`, 'error')
	ElMessageBox.confirm('确定为该订单生成取货核销码？','提示',{confirmButtonText:'是',cancelButtonText:'否',type:'warning'})
		.then(() => context?.$http({url:`orders/createPickupCode/${row.id}`,method:'post'})
			.then(res => context?.$toolUtil.message(res?.data?.data?.pickupCode ? `核销码：${res.data.data.pickupCode}` : '核销码已生成','success',() => getList())))
		.catch(swallowActionError)
}
const verifyPickupCode = row => {
	if (!canTransit(row.status, '已完成')) return context?.$toolUtil.message(`订单状态为${row.status}，不可核销完成`, 'error')
	ElMessageBox.prompt('请输入买家提供的取货核销码','订单核销',{confirmButtonText:'核销',cancelButtonText:'取消',inputPattern:/^[A-Za-z0-9_-]{4,32}$/,inputErrorMessage:'核销码格式不正确'})
		.then(({value}) => context?.$http({url:'orders/verifyPickupCode',method:'post',data:{orderId:row.id,pickupCode:value}})
			.then(() => context?.$toolUtil.message('核销成功，订单已完成','success',() => getList())))
		.catch(swallowActionError)
}
const cancelOrder = row => ElMessageBox.prompt('请输入取消原因','取消订单',{confirmButtonText:'确认取消',cancelButtonText:'返回',inputValue:'用户取消订单'})
	.then(({value}) => context?.$http({url:`orders/cancel/${row.id}`,method:'post',data:{cancelReason:value || '用户取消订单'}})
		.then(() => context?.$toolUtil.message('订单已取消','success',() => getList())))
	.catch(swallowActionError)
const showLogs = row => context?.$http({url:`orders/statusLogs/${row.id}`,method:'get'}).then(res => {
	statusLogs.value = res?.data?.data || []
	logDialogVisible.value = true
}).catch(swallowActionError)

onMounted(() => {
	if (route.query.orderid) searchQuery.value.orderid = String(route.query.orderid)
	if (route.query.checkoutNo) searchQuery.value.checkoutNo = String(route.query.checkoutNo)
	if (route.query.id) searchQuery.value.id = String(route.query.id)
	getList()
})
</script>

<style lang="scss" scoped>
.buyer_order_layout,
.seller_order_layout {
	display: grid;
	grid-template-columns: 280px minmax(0, 1fr);
	gap: 16px;
	align-items: start;
}
.batch_sidebar {
	position: sticky;
	top: 12px;
	max-height: calc(100vh - 220px);
	overflow-y: auto;
	padding: 14px;
	border: 1px solid var(--app-border, #dfe6e2);
	border-radius: 12px;
	background: #fff;
	box-shadow: 0 10px 24px rgba(31, 45, 61, 0.06);
}
.batch_sidebar_title {
	margin-bottom: 12px;
	color: var(--app-text-main, #17231f);
	font-size: 15px;
	font-weight: 800;
}
.batch_nav_item {
	padding: 12px;
	margin-bottom: 10px;
	border: 1px solid #e2e9e6;
	border-radius: 10px;
	background: #f8faf9;
	cursor: pointer;
	transition: border-color 0.18s ease, background 0.18s ease, box-shadow 0.18s ease;
}
.batch_nav_item:hover,
.batch_nav_item.active {
	border-color: #0f766e;
	background: #edf7f5;
	box-shadow: 0 8px 18px rgba(15, 118, 110, 0.1);
}
.batch_nav_item.all {
	background: #fff7e6;
}
.batch_nav_main {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 10px;
	color: var(--app-text-main, #17231f);
	font-weight: 800;
}
.batch_nav_main span {
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}
.batch_nav_main strong {
	min-width: 28px;
	height: 24px;
	padding: 0 8px;
	border-radius: 999px;
	background: #0f766e;
	color: #fff;
	font-size: 12px;
	line-height: 24px;
	text-align: center;
}
.batch_nav_meta,
.batch_nav_code {
	margin-top: 6px;
	color: var(--app-text-muted, #667772);
	font-size: 12px;
	line-height: 1.5;
	word-break: break-all;
}
.batch_nav_code {
	color: #a16207;
	font-weight: 700;
}
.batch_table_panel {
	min-width: 0;
}
.batch_table_head {
	margin-bottom: 12px;
	padding: 14px 16px;
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 12px;
	border: 1px solid var(--app-border, #dfe6e2);
	border-radius: 12px;
	background: #fff;
}
.panel_title {
	color: var(--app-text-main, #17231f);
	font-size: 16px;
	font-weight: 800;
}
.panel_meta {
	margin-top: 4px;
	color: var(--app-text-muted, #667772);
	font-size: 13px;
}
.batch_card {
	border: 1px solid var(--app-border, #dfe6e2);
	border-radius: 12px;
	background: #fff;
	box-shadow: 0 10px 24px rgba(31, 45, 61, 0.08);
	overflow: hidden;
}
.batch_head {
	padding: 16px 18px;
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 16px;
	background: #f7fbfa;
	border-bottom: 1px solid var(--app-border, #dfe6e2);
}
.batch_no {
	color: var(--app-text-main, #17231f);
	font-size: 16px;
	font-weight: 800;
}
.batch_meta,
.item_desc {
	margin-top: 5px;
	color: var(--app-text-muted, #667772);
	font-size: 13px;
}
.batch_side {
	text-align: right;
	display: flex;
	flex-direction: column;
	align-items: flex-end;
	gap: 8px;
}
.pickup_code {
	padding: 5px 10px;
	border-radius: 999px;
	background: #fff7e6;
	color: #a16207;
	font-size: 13px;
	font-weight: 800;
}
.batch_items {
	padding: 4px 18px;
}
.buyer_order_items {
	padding: 4px 18px;
	border: 1px solid var(--app-border, #dfe6e2);
	border-radius: 12px;
	background: #fff;
}
.batch_item {
	padding: 14px 0;
	display: grid;
	grid-template-columns: 72px minmax(180px, 1fr) 100px 90px 220px;
	align-items: center;
	gap: 14px;
	border-bottom: 1px solid #edf1ef;
}
.batch_item:last-child {
	border-bottom: 0;
}
.item_pic {
	width: 72px;
	height: 72px;
	border-radius: 10px;
	overflow: hidden;
	background: #edf5f2;
}
.item_pic_empty {
	display: flex;
	align-items: center;
	justify-content: center;
	color: #6b7f79;
	font-size: 12px;
}
.item_title {
	color: var(--app-text-main, #17231f);
	font-weight: 800;
	line-height: 1.4;
}
.item_amount {
	color: #d35400;
	font-size: 18px;
	font-weight: 900;
}
.item_status {
	justify-self: start;
}
.item_actions {
	display: flex;
	gap: 8px;
	flex-wrap: wrap;
	justify-content: flex-end;
}
.log_title {
	color: var(--app-text-main);
	font-weight: 700;
	margin-bottom: 4px;
}
.log_desc {
	color: var(--app-text-muted);
	font-size: 13px;
	line-height: 1.7;
}
@media (max-width: 900px) {
	.buyer_order_layout,
	.seller_order_layout {
		grid-template-columns: 1fr;
	}
	.batch_sidebar {
		position: static;
		max-height: none;
	}
	.batch_head {
		align-items: flex-start;
		flex-direction: column;
	}
	.batch_side {
		text-align: left;
		align-items: flex-start;
	}
	.batch_item {
		grid-template-columns: 64px minmax(0, 1fr);
	}
	.item_amount,
	.item_status,
	.item_actions {
		grid-column: 2;
		justify-self: start;
	}
}
</style>
