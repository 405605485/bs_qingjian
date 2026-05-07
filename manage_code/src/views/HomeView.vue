<template>
	<div class="home_view">
		<div class="hero_card">
			<div class="hero_deco hero_deco1"></div>
			<div class="hero_deco hero_deco2"></div>
			<div class="hero_deco hero_deco3"></div>
			<div class="hero_content">
				<div class="hero_badge">{{ isAdmin ? '校园二手交易管理后台' : '校园二手交易平台' }}</div>
				<div class="hero_title">欢迎使用 {{ projectName }}</div>
				<div class="hero_desc">
					{{ isAdmin ? '校园二手交易平台统一管理后台，支持 PC 与移动端浏览器流畅访问。' : '浏览校园好物、发布闲置，支持 PC 与移动端浏览器流畅使用。' }}
				</div>
			</div>
		</div>

		<div class="stats_row">
			<div class="stat_card stat_card_primary">
				<div class="stat_ribbon"></div>
				<div class="stat_icon">👥</div>
				<div class="stat_num">{{ stats.userCount }}</div>
				<div class="stat_label">注册用户数</div>
			</div>
			<div class="stat_card stat_card_accent">
				<div class="stat_ribbon"></div>
				<div class="stat_icon">🛍</div>
				<div class="stat_num">{{ stats.goodsCount }}</div>
				<div class="stat_label">商品总数</div>
			</div>
			<div v-if="isAdmin" class="stat_card stat_card_sub">
				<div class="stat_ribbon"></div>
				<div class="stat_icon">📦</div>
				<div class="stat_num">{{ stats.orderCount }}</div>
				<div class="stat_label">订单总数</div>
			</div>
		</div>

		<div class="chart_row" :class="{ chart_row_user: !isAdmin }">
			<div v-if="isAdmin" class="chart_card">
				<div class="chart_header">
					<span class="chart_title">📈 近 7 日订单趋势</span>
				</div>
				<div class="chart_body"><div ref="orderChartRef" style="height: 300px"></div></div>
			</div>
			<div class="chart_card">
				<div class="chart_header">
					<span class="chart_title">📊 商品类型分布</span>
				</div>
				<div class="chart_body"><div ref="typeChartRef" style="height: 300px"></div></div>
			</div>
			<div v-if="isAdmin" class="chart_card">
				<div class="chart_header">
					<span class="chart_title">🧭 商品审核状态分布</span>
				</div>
				<div class="chart_body"><div ref="auditChartRef" style="height: 300px"></div></div>
			</div>
		</div>
	</div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref, getCurrentInstance, inject, nextTick } from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties
const echarts = inject('echarts', context?.$echarts)
const projectName = context?.$project?.projectName || '校园二手交易平台'

const roleName = String(context?.$toolUtil?.storageGet('role') || '')
const sessionTable = String(context?.$toolUtil?.storageGet('sessionTable') || '')
const isAdmin = ref(roleName.includes('管理员') || sessionTable === 'users')

const orderChartRef = ref(null)
const typeChartRef = ref(null)
const auditChartRef = ref(null)
const stats = ref({ userCount: 0, goodsCount: 0, orderCount: 0 })

let orderChart = null
let typeChart = null
let auditChart = null
let isUnmounted = false

const themeColors = ['#2f4673', '#4f6388', '#c9ab52', '#2f8f62', '#6d7f9f', '#d95b5b', '#8a96ab', '#8e7a43']

const getTableCount = async (tableName) => {
	try {
		const res = await context?.$http({
			url: `${tableName}/page`,
			method: 'get',
			params: { page: 1, limit: 1, sort: 'id', order: 'desc' },
		})
		return Number(res?.data?.data?.total || 0)
	} catch {
		return 0
	}
}

const fetchGoodsTypeGroups = async () => {
	try {
		const res = await context?.$http({ url: 'group/shangpinxinxi/shangpinleixing', method: 'get' })
		return Array.isArray(res?.data?.data) ? res.data.data : []
	} catch {
		return []
	}
}

const loadStats = async () => {
	if (isAdmin.value) {
		const [userCount, goodsCount, orderCount] = await Promise.all([
			getTableCount('yonghu'),
			getTableCount('shangpinxinxi'),
			getTableCount('orders'),
		])
		stats.value = { userCount, goodsCount, orderCount }
		return
	}

	const groupRows = await fetchGoodsTypeGroups()
	const goodsCount = groupRows.reduce((sum, row) => sum + (Number(row.total) || 0), 0)
	const userCount = await getTableCount('yonghu')
	stats.value = { userCount, goodsCount, orderCount: 0 }
}

const getRecentOrderSeries = async () => {
	try {
		const res = await context?.$http({
			url: 'orders/page',
			method: 'get',
			params: { page: 1, limit: 200, sort: 'id', order: 'desc' },
		})
		const rows = res?.data?.data?.list || []
		const map = new Map()
		const today = new Date()
		for (let i = 6; i >= 0; i--) {
			const d = new Date(today)
			d.setDate(today.getDate() - i)
			const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
			map.set(key, 0)
		}
		rows.forEach((item) => {
			if (!item.addtime) return
			const day = String(item.addtime).slice(0, 10)
			if (map.has(day)) map.set(day, map.get(day) + 1)
		})
		return { x: [...map.keys()], y: [...map.values()] }
	} catch {
		return { x: ['D1', 'D2', 'D3', 'D4', 'D5', 'D6', 'D7'], y: [0, 0, 0, 0, 0, 0, 0] }
	}
}

const getTypeDistribution = async () => {
	try {
		const rows = await fetchGoodsTypeGroups()
		return rows
			.map((row) => ({
				name: String(row.shangpinleixing || '未分类').trim() || '未分类',
				value: Number(row.total) || 0,
			}))
			.filter((i) => i.value > 0)
	} catch {
		return []
	}
}

const getAuditDistribution = async () => {
	try {
		const [goodsRes, reportRes] = await Promise.all([
			context?.$http({
				url: 'shangpinxinxi/page',
				method: 'get',
				params: { page: 1, limit: 500, sort: 'id', order: 'desc' },
			}),
			context?.$http({
				url: 'userReport/page',
				method: 'get',
				params: { page: 1, limit: 200, sort: 'id', order: 'desc' },
			}),
		])

		const rows = goodsRes?.data?.data?.list || []
		const reports = reportRes?.data?.data?.list || []
		const map = new Map([
			['待审核', 0],
			['通过', 0],
			['驳回', 0],
			['下架', 0],
			['举报待处理', 0],
		])

		rows.forEach((item) => {
			const status = String(item.status || '待审核')
			map.set(status, (map.get(status) || 0) + 1)
		})

		reports.forEach((item) => {
			const status = String(item.status || '')
			if (status === '待处理' || status === '处理中') {
				map.set('举报待处理', (map.get('举报待处理') || 0) + 1)
			}
		})

		return [...map.entries()].map(([name, value]) => ({ name, value }))
	} catch {
		return []
	}
}

const renderOrderChart = async () => {
	if (!isAdmin.value || !echarts || !orderChartRef.value) return
	if (orderChart) {
		orderChart.dispose()
		orderChart = null
	}
	const currentChart = echarts.init(orderChartRef.value)
	orderChart = currentChart
	const orderSeries = await getRecentOrderSeries()
	if (isUnmounted || orderChart !== currentChart) return
	currentChart.setOption({
		tooltip: { trigger: 'axis', backgroundColor: '#fff', borderColor: '#dbe2ee', textStyle: { color: '#101828' } },
		grid: { left: 40, right: 20, top: 30, bottom: 30 },
		xAxis: { type: 'category', data: orderSeries.x, axisLine: { lineStyle: { color: '#dbe2ee' } }, axisLabel: { color: '#4f6388' } },
		yAxis: { type: 'value', splitLine: { lineStyle: { color: '#edf1f7' } }, axisLabel: { color: '#4f6388' } },
		series: [
			{
				type: 'line',
				smooth: true,
				data: orderSeries.y,
				lineStyle: { width: 3, color: '#2f4673' },
				areaStyle: {
					color: {
						type: 'linear',
						x: 0,
						y: 0,
						x2: 0,
						y2: 1,
						colorStops: [
							{ offset: 0, color: 'rgba(47,70,115,0.20)' },
							{ offset: 1, color: 'rgba(47,70,115,0.03)' },
						],
					},
				},
				itemStyle: { color: '#2f4673', borderColor: '#fff', borderWidth: 2 },
				symbolSize: 8,
			},
		],
	})
}

const renderTypeChart = async () => {
	if (!echarts || !typeChartRef.value) return
	if (typeChart) {
		typeChart.dispose()
		typeChart = null
	}
	const currentChart = echarts.init(typeChartRef.value)
	typeChart = currentChart
	const typeSeries = await getTypeDistribution()
	if (isUnmounted || typeChart !== currentChart) return
	currentChart.setOption({
		tooltip: { trigger: 'item', backgroundColor: '#fff', borderColor: '#dbe2ee', textStyle: { color: '#101828' } },
		series: [
			{
				type: 'pie',
				radius: ['40%', '70%'],
				data: typeSeries.length ? typeSeries : [{ name: '暂无数据', value: 1 }],
				itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 3 },
				label: { color: '#344054', fontWeight: 600 },
				color: themeColors,
			},
		],
	})
}

const renderAuditChart = async () => {
	if (!isAdmin.value || !echarts || !auditChartRef.value) return
	if (auditChart) {
		auditChart.dispose()
		auditChart = null
	}
	const currentChart = echarts.init(auditChartRef.value)
	auditChart = currentChart
	const auditSeries = await getAuditDistribution()
	const source = auditSeries.length ? auditSeries : [{ name: '待审核', value: 0 }]
	if (isUnmounted || auditChart !== currentChart) return
	currentChart.setOption({
		tooltip: { trigger: 'axis', backgroundColor: '#fff', borderColor: '#dbe2ee', textStyle: { color: '#101828' } },
		grid: { left: 40, right: 20, top: 20, bottom: 30 },
		xAxis: {
			type: 'category',
			data: source.map((i) => i.name),
			axisLine: { lineStyle: { color: '#dbe2ee' } },
			axisLabel: { color: '#4f6388' },
		},
		yAxis: { type: 'value', splitLine: { lineStyle: { color: '#edf1f7' } }, axisLabel: { color: '#4f6388' } },
		series: [
			{
				type: 'bar',
				data: source.map((i) => i.value),
				itemStyle: {
					borderRadius: [8, 8, 0, 0],
					color: {
						type: 'linear',
						x: 0,
						y: 0,
						x2: 0,
						y2: 1,
						colorStops: [
							{ offset: 0, color: '#2f4673' },
							{ offset: 1, color: '#4f6388' },
						],
					},
				},
				barWidth: 28,
			},
		],
	})
}

const handleResize = () => {
	orderChart?.resize()
	typeChart?.resize()
	auditChart?.resize()
}

onMounted(async () => {
	isUnmounted = false
	await loadStats()
	await nextTick()
	await renderOrderChart()
	await renderTypeChart()
	await renderAuditChart()
	window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
	isUnmounted = true
	window.removeEventListener('resize', handleResize)
	if (orderChart) {
		orderChart.dispose()
		orderChart = null
	}
	if (typeChart) {
		typeChart.dispose()
		typeChart = null
	}
	if (auditChart) {
		auditChart.dispose()
		auditChart = null
	}
})
</script>

<style lang="scss">
.home_view {
	padding: 18px 20px 24px;
	margin: 0;
	min-height: calc(100vh - 130px);
}

.hero_card {
	position: relative;
	overflow: hidden;
	padding: 44px 32px;
	border-radius: var(--app-radius-lg);
	background: linear-gradient(135deg, #42597f 0%, #2f4673 100%);
	box-shadow: 0 16px 40px rgba(16, 24, 40, 0.2), 0 4px 12px rgba(16, 24, 40, 0.08);
	min-height: 240px;
	display: flex;
	align-items: center;
	justify-content: center;
}

.hero_content {
	position: relative;
	z-index: 1;
	text-align: center;
}

.hero_deco {
	position: absolute;
	border-radius: 50%;
	opacity: 0.15;
	animation: deco-float 6s ease-in-out infinite;
}

.hero_deco1 {
	width: 180px;
	height: 180px;
	background: #d8be72;
	top: -40px;
	right: -30px;
	animation-delay: 0s;
}

.hero_deco2 {
	width: 120px;
	height: 120px;
	background: #8ea0bd;
	bottom: -30px;
	left: 10%;
	animation-delay: 2s;
}

.hero_deco3 {
	width: 80px;
	height: 80px;
	background: #64789a;
	top: 20%;
	right: 15%;
	animation-delay: 4s;
}

@keyframes deco-float {
	0%,
	100% {
		transform: translateY(0) scale(1);
	}

	50% {
		transform: translateY(-14px) scale(1.08);
	}
}

.hero_badge {
	display: inline-block;
	padding: 7px 16px;
	margin-bottom: 14px;
	border-radius: var(--app-radius-pill);
	background: rgba(255, 255, 255, 0.18);
	border: 1px solid rgba(255, 255, 255, 0.25);
	color: #fff;
	font-size: 13px;
	font-weight: 700;
}

.hero_title {
	margin: 0;
	color: #fff;
	font-weight: 800;
	font-size: clamp(24px, 4vw, 40px);
	line-height: 1.2;
	text-align: center;
}

.hero_desc {
	max-width: 680px;
	margin: 14px auto 0;
	color: rgba(255, 255, 255, 0.85);
	font-size: 15px;
	line-height: 1.7;
}

.stats_row {
	display: flex;
	gap: 16px;
	flex-wrap: wrap;
	padding: 20px 0;
}

.stat_card {
	flex: 1;
	min-width: 180px;
	border-radius: var(--app-radius);
	background: var(--app-card-bg);
	border: 2px solid var(--app-border);
	box-shadow: var(--app-shadow);
	padding: 0 24px 24px;
	text-align: center;
	overflow: hidden;
	transition: var(--app-transition);
}

.stat_card:hover {
	transform: translateY(-4px);
	box-shadow: var(--app-shadow-lg);
}

.stat_ribbon {
	height: 5px;
	margin: 0 -24px 16px;
}

.stat_card_primary .stat_ribbon {
	background: linear-gradient(90deg, #2f4673, #5b6f95);
}

.stat_card_accent .stat_ribbon {
	background: linear-gradient(90deg, #c9ab52, #d8be72);
}

.stat_card_sub .stat_ribbon {
	background: linear-gradient(90deg, #4f6388, #8a96ab);
}

.stat_icon {
	font-size: 36px;
	margin-bottom: 6px;
}

.stat_num {
	font-size: 32px;
	font-weight: 800;
	line-height: 1.4;
	background: linear-gradient(135deg, #42597f 0%, #2f4673 100%);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	background-clip: text;
}

.stat_label {
	font-size: 13px;
	font-weight: 600;
	color: var(--app-text-muted);
	margin-top: 2px;
}

.chart_row {
	display: flex;
	gap: 16px;
	flex-wrap: wrap;
	padding: 0 0 20px;
}

.chart_row_user .chart_card {
	flex: 1 1 100%;
	min-width: 100%;
}

.chart_card {
	flex: 1;
	min-width: 320px;
	border-radius: var(--app-radius);
	background: var(--app-card-bg);
	border: 2px solid var(--app-border);
	box-shadow: var(--app-shadow);
	overflow: hidden;
	transition: var(--app-transition);
}

.chart_card:hover {
	transform: translateY(-4px);
	box-shadow: var(--app-shadow-lg);
}

.chart_header {
	padding: 16px 20px;
	background: linear-gradient(135deg, var(--app-primary-light) 0%, var(--app-accent-light) 100%);
	border-bottom: 2px solid var(--app-border);
}

.chart_title {
	font-size: 15px;
	font-weight: 700;
	color: var(--app-text-main);
}

.chart_body {
	padding: 16px;
}

@media (max-width: 768px) {
	.home_view {
		padding: 12px;
		min-height: auto;
	}

	.hero_card {
		padding: 28px 18px;
		min-height: 200px;
		border-radius: var(--app-radius);
	}

	.hero_desc {
		font-size: 14px;
	}

	.stats_row .stat_card,
	.chart_row .chart_card {
		min-width: 100%;
	}
}
</style>
