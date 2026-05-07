<template>
	<div class="app-contain">
		<div class="page_form_header">
			<div class="page_form_badge">💌 消息中心</div>
			<h2 class="page_form_title">消息中心</h2>
			<p class="page_form_desc">集中查看订单、评论与审核通知。</p>
		</div>

		<div class="toolbar">
			<el-select v-model="query.type" placeholder="消息类型" clearable class="toolbar_item">
				<el-option label="全部" value=""></el-option>
				<el-option label="订单消息" value="order"></el-option>
				<el-option label="评论消息" value="comment"></el-option>
				<el-option label="审核消息" value="audit"></el-option>
			</el-select>
			<el-select v-model="query.read" placeholder="阅读状态" clearable class="toolbar_item">
				<el-option label="全部" value=""></el-option>
				<el-option label="未读" value="0"></el-option>
				<el-option label="已读" value="1"></el-option>
			</el-select>
			<el-button type="primary" @click="searchClick">查询</el-button>
			<el-button @click="markAllRead">全部已读</el-button>
		</div>

		<el-table :data="list" border :stripe="true" v-loading="loading" @row-click="rowClick">
			<el-table-column prop="title" label="标题" min-width="220"></el-table-column>
			<el-table-column prop="content" label="内容" min-width="320"></el-table-column>
			<el-table-column prop="typeText" label="类型" width="110"></el-table-column>
			<el-table-column prop="statusText" label="状态" width="100"></el-table-column>
			<el-table-column prop="addtime" label="时间" width="180"></el-table-column>
			<el-table-column label="操作" width="160">
				<template #default="scope">
					<el-button size="small" type="primary" plain :disabled="scope.row.isread == 1" @click.stop="markRead(scope.row)">
						标为已读
					</el-button>
					<el-button size="small" type="success" plain @click.stop="goDetail(scope.row)">
						查看
					</el-button>
				</template>
			</el-table-column>
		</el-table>
	</div>
</template>

<script setup>
import { ref, getCurrentInstance } from 'vue'
import { useRouter } from 'vue-router'
const context = getCurrentInstance()?.appContext.config.globalProperties
const router = useRouter()

const query = ref({
	type: '',
	read: ''
})
const loading = ref(false)
const list = ref([])

const mapTypeText = (type) => {
	if (type === 'order') return '订单消息'
	if (type === 'comment') return '评论消息'
	if (type === 'audit') return '审核消息'
	return '系统消息'
}

const getList = () => {
	loading.value = true
	context?.$http({
		url: 'message/page',
		method: 'get',
		params: {
			page: 1,
			limit: 50,
			type: query.value.type || undefined,
			isread: query.value.read === '' ? undefined : query.value.read,
			sort: 'id',
			order: 'desc'
		}
	}).then((res) => {
		const rows = res?.data?.data?.list || []
		list.value = rows.map((item) => ({
			...item,
			typeText: mapTypeText(item.type),
			statusText: item.isread == 1 ? '已读' : '未读'
		}))
	}).catch(() => {
		list.value = []
	}).finally(() => {
		loading.value = false
	})
}

const markRead = (row) => {
	if (!row || !row.id || row.isread == 1) return
	context?.$http({
		url: `message/read/${row.id}`,
		method: 'post'
	}).then(() => {
		row.isread = 1
		row.statusText = '已读'
	})
}

const rowClick = (row) => {
	goDetail(row)
}

const goOrder = (row) => {
	const orderid = row.orderid || row.orderId || ''
	if (orderid) {
		router.push(`/orders?orderid=${encodeURIComponent(orderid)}`)
		return true
	}
	const orderDbId = row.bizid || row.bizId || row.id
	if (orderDbId) {
		router.push(`/orders?id=${encodeURIComponent(orderDbId)}`)
		return true
	}
	router.push('/orders')
	return true
}

const goComment = (row) => {
	// 评论列表依赖 refid（商品id）
	const refid = row.refid || row.refId || row.goodid || row.goodId || row.bizid || row.bizId
	const commentId = row.commentid || row.commentId || row.targetid || row.targetId
	if (refid) {
		const extra = commentId ? `&commentId=${encodeURIComponent(commentId)}` : ''
		router.push(`/discussshangpinxinxi?refid=${encodeURIComponent(refid)}${extra}`)
		return true
	}
	router.push('/discussshangpinxinxi')
	return true
}

const goDetail = (row) => {
	if (!row) return
	// 点击查看时自动将未读标记为已读（异步）
	if (row.isread != 1) {
		markRead(row)
	}
	if (row.type === 'order') {
		goOrder(row)
		return
	}
	if (row.type === 'comment') {
		goComment(row)
		return
	}
	// audit/system 默认跳消息中心，不强跳
}

const searchClick = () => {
	getList()
}

const markAllRead = () => {
	context?.$http({
		url: 'message/readAll',
		method: 'post'
	}).then(() => {
		context?.$toolUtil.message('全部消息已设为已读', 'success')
		getList()
	})
}

getList()
</script>

<style lang="scss" scoped>
.page_form_header { padding: 4px 0 18px; }
.page_form_badge {
	display: inline-flex; padding: 7px 14px; border-radius: var(--app-radius-pill);
	background: var(--app-gradient-soft); color: #1d4ed8;
	font-size: 12px; font-weight: 700;
}
.page_form_title { margin: 14px 0 8px; color: var(--app-text-main); font-size: 28px; font-weight: 800; }
.page_form_desc { margin: 0; color: var(--app-text-muted); font-size: 14px; line-height: 1.8; }
.toolbar {
	display: flex; gap: 10px; align-items: center;
	margin: 0 0 16px; flex-wrap: wrap;
}
.toolbar_item { width: 180px; }
</style>

