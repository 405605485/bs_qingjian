
<template>
	<div>
		<div class="app-contain goods-page">
			<template v-if="buyerMode && btnAuth('shangpinxinxi','查看')">
				<section class="market_home">
					<div class="market_header">
						<div class="market_brand">
							<div class="market_logo">Z</div>
							<div>
								<div class="market_title">校园闲置优选</div>
								<div class="market_subtitle">课本、数码、宿舍好物，一站式淘校园二手</div>
							</div>
						</div>
						<el-form :model="searchQuery" class="market_search">
							<el-input
								v-model="searchQuery.shangpinbiaoti"
								class="market_keyword"
								placeholder="搜索教材、耳机、平板、宿舍用品"
								clearable
								@keyup.enter="searchClick()"
							></el-input>
							<el-select
								v-model="searchQuery.shangpinleixing"
								class="market_type"
								placeholder="全部类型"
								filterable
								clearable
								@change="categoryFieldChange"
							>
								<el-option
									v-for="item in selectableCategories"
									:key="item.value"
									:label="item.name"
									:value="item.value"
								></el-option>
							</el-select>
							<el-button class="market_search_btn" type="primary" @click="searchClick()">搜索</el-button>
							<el-button class="market_reset_btn" @click="resetSearch()">重置</el-button>
						</el-form>
						<div class="market_actions">
							<el-button type="success" @click="addClick" v-if="btnAuth('shangpinxinxi','新增')">发布闲置</el-button>
						</div>
					</div>

					<div class="market_hero">
						<aside class="market_category_panel">
							<div class="panel_title">商品分类</div>
							<button
								class="category_all"
								:class="{ active: !searchQuery.shangpinleixing }"
								@click="selectCategory('')"
							>
								<span>全部商品</span>
								<em>All</em>
							</button>
							<div class="category_group" v-for="group in categoryPanelGroups" :key="group.key">
								<span class="category_icon">{{ group.icon }}</span>
								<div class="category_links">
									<button
										v-for="item in group.items"
										:key="item.value"
										:class="{ active: searchQuery.shangpinleixing === item.value }"
										@click="selectCategory(item.value)"
									>
										{{ item.name }}
									</button>
								</div>
							</div>
						</aside>

						<section class="market_carousel">
							<el-carousel height="100%" indicator-position="outside" arrow="hover">
								<el-carousel-item v-for="slide in heroSlides" :key="slide.key">
									<div class="hero_slide" :class="slide.tone" @click="openSlide(slide)">
										<div class="hero_copy">
											<div class="hero_badge">{{ slide.badge }}</div>
											<h2>{{ slide.title }}</h2>
											<p>{{ slide.desc }}</p>
											<span>立即看看</span>
										</div>
										<div class="hero_visual">
											<el-image v-if="slide.image" :src="slide.image" fit="cover"></el-image>
											<div v-else class="hero_placeholder">{{ slide.short }}</div>
										</div>
									</div>
								</el-carousel-item>
							</el-carousel>
						</section>

						<aside class="market_promo_panel">
							<div
								class="promo_card"
								v-for="item in promoCards"
								:key="item.title"
								:class="item.tone"
								@click="selectCategory(item.category)"
							>
								<div>
									<strong>{{ item.title }}</strong>
									<span>{{ item.desc }}</span>
								</div>
								<i>{{ item.mark }}</i>
							</div>
						</aside>
					</div>

					<div class="market_quickbar">
						<div class="quick_title">热门搜索</div>
						<button v-for="keyword in hotKeywords" :key="keyword" @click="applyKeyword(keyword)">
							{{ keyword }}
						</button>
					</div>

					<section class="market_goods_section" v-loading="listLoading">
						<div class="section_head">
							<div>
								<h3>{{ currentCategoryName }}</h3>
								<p>按当前搜索条件展示可购买、已通过审核且有库存的商品</p>
							</div>
							<div class="section_sort">
								<el-select v-model="searchQuery.sortField" size="small" @change="searchClick()">
									<el-option label="最新发布" value="id"></el-option>
									<el-option label="价格优先" value="price"></el-option>
									<el-option label="成色优先" value="shangpinchengse"></el-option>
								</el-select>
								<el-select v-model="searchQuery.sortOrder" size="small" @change="searchClick()">
									<el-option label="降序" value="desc"></el-option>
									<el-option label="升序" value="asc"></el-option>
								</el-select>
							</div>
						</div>
						<el-empty v-if="!displayList.length && !listLoading" description="没有找到符合条件的商品"></el-empty>
						<div v-else class="goods_grid">
							<el-row :gutter="20">
								<el-col v-for="item in displayList" :key="item.id" :xs="24" :sm="12" :md="8" :lg="6" :xl="6">
									<el-card class="goods_card" shadow="hover" @click="openGoods(item)">
										<div class="goods_cover">
											<el-image
												v-if="firstPic(item)"
												:src="imgUrl(firstPic(item))"
												fit="cover"
												lazy
											/>
											<div v-else class="goods_cover_empty">无图片</div>
										</div>
										<div class="goods_meta">
											<div class="goods_title" :title="item.shangpinbiaoti">{{ item.shangpinbiaoti }}</div>
											<div class="goods_tags">
												<span v-if="item.shangpinleixing" class="goods_tag">{{ item.shangpinleixing }}</span>
												<span v-if="item.shangpinchengse" class="goods_tag muted">{{ item.shangpinchengse }}</span>
											</div>
											<div class="goods_sub">
												<span class="goods_price">¥ {{ item.price }}</span>
												<div class="goods_sub_right">
													<span class="goods_stock">库存 {{ item.alllimittimes ?? 0 }}</span>
													<span class="goods_like_count">点赞 {{ likeCount(item.id) }}</span>
												</div>
											</div>
											<div class="goods_feedback_row">
												<el-button
													class="goods_like_btn"
													size="small"
													:type="hasLiked(item.id) ? 'success' : 'default'"
													@click.stop="likeGoods(item)"
												>
													{{ hasLiked(item.id) ? '已点赞' : '点赞' }}
												</el-button>
											</div>
											<div class="goods_seller" :title="sellerName(item)">
												<span class="seller_badge">商家发布</span>
												<span class="seller_name">{{ sellerName(item) }}</span>
											</div>
										</div>
									</el-card>
								</el-col>
							</el-row>
						</div>
					</section>
				</section>
			</template>

			<div v-if="!buyerMode" class="list_search_view">
				<el-form :model="searchQuery" class="search_form goods_search_form" >
					<div class="search_view">
						<div class="search_label">
							商品标题：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.shangpinbiaoti" placeholder="商品标题"
								clearable>
							</el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							商品类型：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.shangpinleixing" placeholder="商品类型" clearable></el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							最低价格：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.minPrice" placeholder="最低价格" clearable></el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							最高价格：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.maxPrice" placeholder="最高价格" clearable></el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							排序字段：
						</div>
						<div class="search_box">
							<el-select class="search_inp" v-model="searchQuery.sortField" placeholder="排序字段" clearable>
								<el-option label="发布时间" value="id"></el-option>
								<el-option label="价格" value="price"></el-option>
								<el-option label="成色" value="shangpinchengse"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							排序方向：
						</div>
						<div class="search_box">
							<el-select class="search_inp" v-model="searchQuery.sortOrder" placeholder="排序方向" clearable>
								<el-option label="降序" value="desc"></el-option>
								<el-option label="升序" value="asc"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
						<el-button class="search_btn" type="default" @click="resetSearch()" size="small">重置</el-button>
					</div>
				</el-form>
				<div class="btn_view goods_toolbar">
					<el-button type="success" @click="addClick" v-if="btnAuth('shangpinxinxi','新增')">新增</el-button>
					<el-button  v-if=" btnAuth('shangpinxinxi','查看')" type="info"  :disabled="selRows.length==1?false:true" @click="infoClick(null)">详情</el-button>
				</div>
			</div>

			<el-table
				v-loading="listLoading"
				border 
				:stripe='true'
				@selection-change="handleSelectionChange" 
				ref="table"
				v-if="!buyerMode && btnAuth('shangpinxinxi','查看')"
				:data="displayList"
				@row-click="listChange">
				<el-table-column :resizable='true' align="left" header-align="left" type="selection" width="55" />
				<el-table-column label="序号" width="70" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">{{ scope.$index + 1}}</template>
				</el-table-column>
				<el-table-column
					 prop="zhanghao"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="账号">
					<template #default="scope">
						{{scope.row.zhanghao}}
					</template>
				</el-table-column>
				<el-table-column
					 prop="shangpinbiaoti"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="商品标题">
					<template #default="scope">
						{{scope.row.shangpinbiaoti}}
					</template>
				</el-table-column>
				<el-table-column
					 prop="shangpinchengse"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="商品成色">
					<template #default="scope">
						{{scope.row.shangpinchengse}}
					</template>
				</el-table-column>
				<el-table-column
					 prop="pinpai"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="品牌">
					<template #default="scope">
						{{scope.row.pinpai}}
					</template>
				</el-table-column>
				<el-table-column
					 prop="shangpinleixing"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="商品类型">
					<template #default="scope">
						{{scope.row.shangpinleixing}}
					</template>
				</el-table-column>
				<el-table-column label="商品图片" width="120" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<div v-if="scope.row.shangpintupian">
							<el-image v-if="scope.row.shangpintupian.substring(0,4)=='http'" preview-teleported
								:preview-src-list="[scope.row.shangpintupian.split(',')[0]]"
								:src="scope.row.shangpintupian.split(',')[0]" style="width:100px;height:100px"></el-image>
							<el-image v-else preview-teleported
								:preview-src-list="[$config.url+scope.row.shangpintupian.split(',')[0]]"
								:src="$config.url+scope.row.shangpintupian.split(',')[0]" style="width:100px;height:100px">
							</el-image>
						</div>
						<div v-else>无图片</div>
					</template>
				</el-table-column>
				<el-table-column
					 prop="price"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="价格">
					<template #default="scope">
						{{scope.row.price}}
					</template>
				</el-table-column>
				<el-table-column
					 prop="onelimittimes"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="单限">
					<template #default="scope">
						{{scope.row.onelimittimes}}
					</template>
				</el-table-column>
				<el-table-column
					 prop="alllimittimes"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="库存">
					<template #default="scope">
						{{scope.row.alllimittimes}}
					</template>
				</el-table-column>
				<el-table-column
					 prop="status"
					 :resizable='true' 
					 :sortable='true' 
					 align="left" 
					 header-align="left"
					label="审核状态">
					<template #default="scope">
						<el-tag :type="statusTagType(scope.row.status)">
							{{ scope.row.status || '待审' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="300" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button type="info" size="small" v-if=" btnAuth('shangpinxinxi','查看')" @click="infoClick(scope.row.id)">详情</el-button>
						<el-button type="primary" size="small" @click="formRef.init(scope.row.id,'edit')" v-if="btnAuth('shangpinxinxi','修改')">修改</el-button>
						<el-button type="danger" size="small" @click="delClick(scope.row.id)" v-if="btnAuth('shangpinxinxi','删除')">删除</el-button>
						<el-button v-if="btnAuth('shangpinxinxi','查看评论')" type="warning" size="small" @click="commentClick(scope.row.id)">查看评论</el-button>
						<el-button type="success" size="small" @click="auditStatusChange(scope.row,'已通过')" v-if="(scope.row.status||'待审')!=='已通过'">通过</el-button>
						<el-button type="danger" size="small" @click="auditStatusChange(scope.row,'驳回')" v-if="(scope.row.status||'待审')!=='驳回'">驳回</el-button>
						<el-button type="warning" size="small" @click="auditStatusChange(scope.row,'下架')" v-if="(scope.row.status||'待审')!=='下架'">下架</el-button>
						<el-button type="primary" size="small" @click="auditStatusChange(scope.row,'已通过')" v-if="(scope.row.status||'待审')==='下架'">恢复</el-button>
					</template>
				</el-table-column>
			</el-table>
			<el-pagination 
				background
				:layout="layouts.join(',')"
				:total="total" 
				:page-size="listQuery.limit"
				prev-text="上一页"
				next-text="下一页"
				:hide-on-single-page="false"
				:style='{"padding":"0","margin":"20px 0 0","whiteSpace":"nowrap","color":"#333","textAlign":"center","width":"100%","fontWeight":"500"}'
				@size-change="sizeChange"
				@current-change="currentChange" 
				@prev-click="prevClick"
				@next-click="nextClick"  />
		</div>
		<formModel ref="formRef" @formModelChange="formModelChange"></formModel>
	</div>
</template>
<script setup>
	import axios from 'axios'
	import {
		reactive,
		ref,
		getCurrentInstance,
		nextTick,
		onMounted,
		watch,
		computed,
	} from 'vue'
	import {
		useRoute,
		useRouter
	} from 'vue-router'
	import {
		ElMessageBox
	} from 'element-plus'
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	import formModel from './formModel.vue'
	
	//基础信息
	const tableName = 'shangpinxinxi'
	const formName = '商品信息'
	const route = useRoute()
	const role = ref(context?.$toolUtil?.storageGet('role') || '')
	const buyerMode = computed(() => role.value === '用户' && String(route.query.mine || '') !== '1')
	//基础信息
	onMounted(()=>{
	})
	//列表数据
	const list = ref(null)
	const table = ref(null)
	const listQuery = ref({
		page: 1,
		limit: 20,
		sort: 'id',
		order: 'desc'
	})
	const searchQuery = ref({
		shangpinbiaoti: '',
		shangpinleixing: '',
		minPrice: '',
		maxPrice: '',
		sortField: 'id',
		sortOrder: 'desc'
	})
	const selRows = ref([])
	const listLoading = ref(false)
	const displayList = ref([])
	const likeStateMap = ref({})
	const categoryList = ref([])
	const fallbackCategories = ['数码配件', '图书资料', '运动户外', '生活用品', '宿舍电器', '美妆护肤', '服饰鞋包', '校园代步']
	const hotKeywords = ['考研资料', '蓝牙耳机', 'MacBook', '平板', '自行车', '宿舍神器', '四六级', '篮球']
	const categoryIcons = ['数', '书', '动', '生', '电', '美', '衣', '行']
	const normalizedCategoryNames = computed(() => {
		const names = [
			...(categoryList.value || []),
			...((displayList.value || []).map(item => item.shangpinleixing)),
			...fallbackCategories
		]
		return [...new Set(names.map(item => String(item || '').trim()).filter(Boolean))]
	})
	const marketCategories = computed(() => {
		const children = normalizedCategoryNames.value.map((name, index) => ({
			name,
			value: name,
			icon: categoryIcons[index % categoryIcons.length]
		}))
		return [{ name: '全部', value: '', icon: '全' }, ...children]
	})
	const selectableCategories = computed(() => marketCategories.value.filter(item => item.value))
	const categoryPanelGroups = computed(() => {
		const categories = selectableCategories.value
		const groups = []
		for (let i = 0; i < categories.length; i += 2) {
			const items = categories.slice(i, i + 2)
			groups.push({
				key: items.map(item => item.value).join('-'),
				icon: items[0]?.icon || '类',
				items
			})
		}
		return groups
	})
	const currentCategoryName = computed(() => {
		return searchQuery.value.shangpinleixing ? `${searchQuery.value.shangpinleixing}专区` : '为你推荐'
	})
	const heroSlides = computed(() => {
		const tones = ['tone_red', 'tone_green', 'tone_blue']
		const goodsSlides = (displayList.value || [])
			.filter(item => firstPic(item))
			.slice(0, 3)
			.map((item, index) => ({
				key: `goods-${item.id}`,
				title: item.shangpinbiaoti || '校园好物限时上新',
				desc: `${item.shangpinleixing || '精选闲置'} · ¥${item.price || 0} · 库存 ${item.alllimittimes ?? 0}`,
				badge: index === 0 ? '今日热卖' : '同校优选',
				image: imgUrl(firstPic(item)),
				short: item.shangpinleixing || '好物',
				tone: tones[index % tones.length],
				goods: item
			}))
		if (goodsSlides.length) return goodsSlides
		return [
			{ key: 'fallback-1', title: '校园数码焕新季', desc: '电脑、耳机、平板，低价淘同校靠谱闲置', badge: '开学必备', short: '数码', tone: 'tone_red', category: '数码配件' },
			{ key: 'fallback-2', title: '考研教材资料站', desc: '课本资料、四六级真题、考研书籍集中找', badge: '学习专区', short: '书籍', tone: 'tone_blue', category: '图书资料' },
			{ key: 'fallback-3', title: '宿舍生活好物集', desc: '台灯、收纳、小家电，让宿舍更舒服', badge: '宿舍精选', short: '生活', tone: 'tone_green', category: '生活用品' }
		]
	})
	const promoCards = computed(() => {
		const tones = ['promo_green', 'promo_purple', 'promo_blue', 'promo_orange']
		return selectableCategories.value
			.slice(0, 4)
			.map((item, index) => ({
				title: item.name,
				desc: index === 0 ? '同校交易 更快到手' : index === 1 ? '低价精选 省心省钱' : index === 2 ? '热门好物 随时刷新' : '品质闲置 值得入手',
				category: item.value,
				mark: item.icon,
				tone: tones[index % tones.length]
			}))
	})
	const fetchCategoryList = async () => {
		try {
			const res = await context?.$http({
				url: 'shangpinleixing/list',
				method: 'get',
				params: { page: 1, limit: 100, sort: 'id', order: 'desc' }
			})
			categoryList.value = (res?.data?.data?.list || [])
				.map(item => item.leixing)
				.filter(Boolean)
		} catch (e) {
			categoryList.value = []
		}
	}
	const selectCategory = (type = '') => {
		searchQuery.value.shangpinleixing = type
		searchClick()
	}
	const categoryFieldChange = () => {
		searchClick()
	}
	const applyKeyword = (keyword) => {
		searchQuery.value.shangpinbiaoti = keyword
		searchClick()
	}
	const openSlide = (slide) => {
		if (slide?.goods) {
			openGoods(slide.goods)
			return
		}
		selectCategory(slide?.category || '')
	}
	const listChange = (row) =>{
		nextTick(()=>{
			table.value.clearSelection()
			table.value.toggleRowSelection(row)
		})
	}
	//列表
	const getList = () => {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery.value))
		params['sort'] = searchQuery.value.sortField || 'id'
		params['order'] = searchQuery.value.sortOrder || 'desc'
		if(searchQuery.value.shangpinbiaoti&&searchQuery.value.shangpinbiaoti!=''){
			params['shangpinbiaoti'] = '%' + searchQuery.value.shangpinbiaoti + '%'
		}
		if(searchQuery.value.shangpinleixing&&searchQuery.value.shangpinleixing!=''){
			params['shangpinleixing'] = searchQuery.value.shangpinleixing
		}
		// 买家模式：走公开 list（默认只出“已通过+未删除”），避免后端按账号过滤
		if (buyerMode.value) {
			params.status = '已通过'
			params.isDeleted = 0
		} else {
			if(route.query.mine == '1' && route.query.owner){
				params['zhanghao'] = route.query.owner
			}
			// 管理端“我的商品”会带 mine=1，让后端按账号过滤
			if (route.query.mine == '1') params.mine = '1'
		}
		context?.$http({
			url: buyerMode.value ? `${tableName}/list` : `${tableName}/page`,
			method: 'get',
			params
		}).then(res => {
			listLoading.value = false
			list.value = res.data.data.list
			displayList.value = (list.value || []).filter(item => {
				const price = Number(item.price || 0)
				const minOk = searchQuery.value.minPrice === '' || price >= Number(searchQuery.value.minPrice)
				const maxOk = searchQuery.value.maxPrice === '' || price <= Number(searchQuery.value.maxPrice)
				// 买家模式额外过滤：库存>0 且 非下架
				if (buyerMode.value) {
					const stockOk = Number(item.alllimittimes || 0) > 0
					const statusOk = ['已通过', '通过'].includes(item.status || '已通过')
					return minOk && maxOk && stockOk && statusOk
				}
				return minOk && maxOk
			})
			total.value = Number(res.data.data.total)
			if (buyerMode.value) {
				const ids = (displayList.value || []).map(item => item.id).filter(Boolean)
				fetchLikeState(ids)
			}
		})
	}

	const firstPic = (item) => {
		const p = item?.shangpintupian
		if (!p) return ''
		return String(p).split(',')[0]
	}
	const imgUrl = (p) => {
		if (!p) return ''
		return String(p).startsWith('http') ? String(p) : (context?.$config?.url + p)
	}
	const sellerName = (item) => {
		return item?.dianpumingcheng || item?.shangjiaxingming || item?.zhanghao || '-'
	}
	const openGoods = (item) => {
		if (!item?.id) return
		formRef.value?.init(item.id, 'info')
	}
	const hasLiked = (id) => {
		return Boolean(likeStateMap.value?.[String(id)]?.liked)
	}
	const likeCount = (id) => {
		return Number(likeStateMap.value?.[String(id)]?.likeCount ?? 0)
	}
	const fetchLikeState = async (ids = []) => {
		const validIds = (ids || []).filter(Boolean)
		if (!validIds.length) {
			likeStateMap.value = {}
			return
		}
		try {
			const res = await context?.$http({
				url: `${tableName}/like/state`,
				method: 'post',
				data: { ids: validIds }
			})
			likeStateMap.value = res?.data?.data || {}
		} catch (e) {
			likeStateMap.value = {}
		}
	}
	const likeGoods = async (item) => {
		if (!item?.id) return
		if (hasLiked(item.id)) {
			context?.$toolUtil?.message('你已点赞该商品', 'warning')
			return
		}
		try {
			const res = await context?.$http({
				url: `${tableName}/like/${item.id}`,
				method: 'post'
			})
			const likeInfo = res?.data || {}
			likeStateMap.value[String(item.id)] = {
				liked: true,
				likeCount: Number(likeInfo.likeCount ?? likeCount(item.id))
			}
			context?.$toolUtil?.message('点赞成功', 'success')
		} catch (e) {}
	}
	//删
	const delClick = (id) => {
		let ids = ref([])
		if (id) {
			ids.value = [id]
		} else {
			if (selRows.value.length) {
				for (let x in selRows.value) {
					ids.value.push(selRows.value[x].id)
				}
			} else {
				return false
			}
		}
		ElMessageBox.confirm(`是否删除选中${formName}`, '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() => {
			context?.$http({
				url: `${tableName}/delete`,
				method: 'post',
				data: ids.value
			}).then(res => {
				context?.$toolUtil.message('删除成功', 'success',()=>{
					getList()
				})
			})
		})
	}
	//多选
	const handleSelectionChange = (e) => {
		selRows.value = e
	}
	//列表数据
	//分页
	const total = ref(0)
	const layouts = ref(["prev","pager","next"])
	const sizeChange = (size) => {
		listQuery.value.limit = size
		getList()
	}
	const currentChange = (page) => {
		listQuery.value.page = page
		getList()
	}
	const prevClick = () => {
		listQuery.value.page = listQuery.value.page - 1
		getList()
	}
	const nextClick = () => {
		listQuery.value.page = listQuery.value.page + 1
		getList()
	}
	//分页
	//权限验证
	const btnAuth = (e,a)=>{
		return context?.$toolUtil.isAuth(e,a)
	}
	//搜索
	const searchClick = () => {
		listQuery.value.page = 1
		getList()
	}
	const resetSearch = () => {
		searchQuery.value = {
			shangpinbiaoti: '',
			shangpinleixing: '',
			minPrice: '',
			maxPrice: '',
			sortField: 'id',
			sortOrder: 'desc'
		}
		searchClick()
	}
	//表单
	const formRef = ref(null)
	const formModelChange=()=>{
		searchClick()
	}
	const addClick = ()=>{
		formRef.value.init()
	}
	const editClick = ()=>{
		if(selRows.value.length){
			formRef.value.init(selRows.value[0].id,'edit')
		}
	}
	
	const infoClick = (id=null)=>{
		if(id){
			formRef.value.init(id,'info')
		}
		else if(selRows.value.length){
			formRef.value.init(selRows.value[0].id,'info')
		}
	}
	// 表单
	// 预览文件
	const preClick = (file) =>{
		if(!file){
			context?.$toolUtil.message('文件不存在','error')
		}
		window.open(context?.$config.url + file)
		// const a = document.createElement('a');
		// a.style.display = 'none';
		// a.setAttribute('target', '_blank');
		// file && a.setAttribute('download', file);
		// a.href = context?.$config.url + file;
		// document.body.appendChild(a);
		// a.click();
		// document.body.removeChild(a);
	}
	// 下载文件
	const download = (file) => {
		if(!file){
			context?.$toolUtil.message('文件不存在','error')
		}
		let arr = file.replace(new RegExp('file/', "g"), "")
		axios.get((location.href.split(context?.$config.name).length>1 ? location.href.split(context?.$config.name)[0] :'') + context?.$config.name + '/file/download?fileName=' + arr, {
			headers: {
				token: context?.$toolUtil.storageGet('Token')
			},
			responseType: "blob"
		}).then(({
			data
		}) => {
			const binaryData = [];
			binaryData.push(data);
			const objectUrl = window.URL.createObjectURL(new Blob(binaryData, {
				type: 'application/pdf;chartset=UTF-8'
			}))
			const a = document.createElement('a')
			a.href = objectUrl
			a.download = arr
			// a.click()
			// 下面这个写法兼容火狐
			a.dispatchEvent(new MouseEvent('click', {
				bubbles: true,
				cancelable: true,
				view: window
			}))
			window.URL.revokeObjectURL(data)
		})
	}


    // 查看评论
	const commentClick=(id)=>{
		context?.$router.push('/discussshangpinxinxi?refid=' + id)
	}
	const statusTagType = (status) => {
		if (status === '已通过' || status === '通过') return 'success'
		if (status === '驳回') return 'danger'
		if (status === '下架') return 'warning'
		return 'info'
	}
	const auditStatusChange = (row, status) => {
		const actionText = status === '已通过' ? '审核通过' : status === '驳回' ? '驳回' : status === '下架' ? '下架' : '更新'
		ElMessageBox.confirm(`确认将该商品设置为【${status}】状态？`, '提示', {
			confirmButtonText: '是',
			cancelButtonText: '否',
			type: 'warning',
		}).then(() => {
			context?.$http({
				url: `${tableName}/update`,
				method: 'post',
				data: {
					...row,
					status
				}
			}).then(() => {
				context?.$toolUtil.message(`${actionText}成功`, 'success', () => {
					getList()
				})
			})
		})
	}
	//初始化
	const init = () => {
		if (buyerMode.value) fetchCategoryList()
		getList()
	}
	init()
</script>
<style lang="scss" scoped>

	.market_home {
		--market-red: #ff3b4f;
		--market-ink: #17231f;
		--market-muted: #65736f;
		--market-line: #e3ece8;
		--market-card: rgba(255, 255, 255, 0.92);
		min-height: 100%;
		padding: 18px;
		border-radius: 24px;
		background:
			radial-gradient(circle at 12% 0%, rgba(255, 91, 91, 0.13), transparent 32%),
			radial-gradient(circle at 92% 16%, rgba(20, 184, 166, 0.18), transparent 32%),
			linear-gradient(135deg, #fff8f5 0%, #f3fbf8 50%, #f8fbff 100%);
		color: var(--market-ink);
	}

	.market_header {
		display: grid;
		grid-template-columns: minmax(220px, 330px) minmax(420px, 1fr) auto;
		gap: 18px;
		align-items: center;
		margin-bottom: 18px;
	}

	.market_brand {
		display: flex;
		align-items: center;
		gap: 12px;
	}

	.market_logo {
		width: 46px;
		height: 46px;
		border-radius: 16px;
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(135deg, #ff2d46, #ff8a3d);
		color: #fff;
		font-size: 24px;
		font-weight: 900;
		box-shadow: 0 14px 28px rgba(255, 59, 79, 0.24);
	}

	.market_title {
		font-size: 26px;
		line-height: 1;
		font-weight: 900;
		letter-spacing: 1px;
		color: #e72335;
	}

	.market_subtitle {
		margin-top: 6px;
		color: var(--market-muted);
		font-size: 13px;
		font-weight: 600;
	}

	.market_search {
		height: 48px;
		padding: 4px;
		display: grid;
		grid-template-columns: minmax(220px, 1fr) 150px 86px 78px;
		gap: 8px;
		align-items: center;
		border: 2px solid var(--market-red);
		border-radius: 16px;
		background: #fff;
		box-shadow: 0 16px 30px rgba(255, 59, 79, 0.1);
	}

	.market_search :deep(.el-input__wrapper),
	.market_search :deep(.el-select__wrapper) {
		min-height: 38px;
		box-shadow: none !important;
		border-radius: 12px;
		background: #f8faf9;
	}

	.market_search :deep(.el-input__inner) {
		font-weight: 700;
		color: var(--market-ink);
	}

	.market_search_btn,
	.market_reset_btn {
		height: 38px !important;
		margin: 0 !important;
		border-radius: 12px !important;
		font-weight: 900 !important;
	}

	.market_search_btn {
		border: 0 !important;
		background: linear-gradient(135deg, #ff334b, #ff7a32) !important;
		color: #fff !important;
	}

	.market_reset_btn {
		border: 1px solid #e5ece9 !important;
		background: #fff !important;
		color: #52635f !important;
	}

	.market_actions {
		display: flex;
		justify-content: flex-end;
	}

	.market_actions :deep(.el-button) {
		height: 48px;
		border: 0;
		border-radius: 16px;
		padding: 0 20px;
		background: linear-gradient(135deg, #0f766e, #14b8a6);
		color: #fff;
		font-weight: 900;
		box-shadow: 0 14px 26px rgba(15, 118, 110, 0.22);
	}

	.market_hero {
		display: grid;
		grid-template-columns: 256px minmax(420px, 1fr) 230px;
		gap: 16px;
		align-items: stretch;
	}

	.market_category_panel,
	.market_carousel,
	.market_promo_panel,
	.market_quickbar,
	.market_goods_section {
		border: 1px solid rgba(255, 255, 255, 0.7);
		background: var(--market-card);
		box-shadow: 0 8px 24px rgba(37, 47, 63, 0.06);
	}

	.market_category_panel {
		min-height: 390px;
		padding: 16px;
		border-radius: 20px;
	}

	.panel_title {
		margin-bottom: 12px;
		font-size: 18px;
		font-weight: 900;
		color: var(--market-ink);
	}

	.category_all,
	.category_group button {
		border: 0;
		background: transparent;
		cursor: pointer;
		font-family: inherit;
	}

	.category_all {
		width: 100%;
		margin-bottom: 10px;
		padding: 10px 12px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		border-radius: 14px;
		background: linear-gradient(135deg, #fff1f2, #fff7ed);
		color: #be123c;
		font-weight: 900;
		text-align: left;
	}

	.category_all em {
		font-style: normal;
		color: rgba(190, 18, 60, 0.55);
	}

	.category_all.active,
	.category_group button.active {
		background: linear-gradient(135deg, #ff334b, #ff7a32);
		color: #fff;
		box-shadow: 0 10px 22px rgba(255, 59, 79, 0.18);
	}

	.category_group {
		display: grid;
		grid-template-columns: 24px 1fr;
		gap: 9px;
		align-items: flex-start;
		padding: 8px 0;
		border-bottom: 1px dashed #e3ece8;
	}

	.category_group:last-child {
		border-bottom: 0;
	}

	.category_icon {
		width: 22px;
		height: 22px;
		border-radius: 8px;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #edf7f5;
		color: #0f766e;
		font-size: 12px;
		font-weight: 900;
	}

	.category_links {
		display: flex;
		flex-wrap: wrap;
		gap: 6px;
	}

	.category_links button {
		padding: 3px 8px;
		border-radius: 999px;
		color: #2f403b;
		font-size: 13px;
		font-weight: 700;
		line-height: 20px;
		transition: all 0.18s ease;
	}

	.category_links button:hover {
		background: #edf7f5;
		color: #0f766e;
	}

	.market_carousel {
		height: 390px;
		overflow: hidden;
		border-radius: 22px;
	}

	.market_carousel :deep(.el-carousel),
	.market_carousel :deep(.el-carousel__container) {
		height: 100% !important;
	}

	.market_carousel :deep(.el-carousel__indicators--outside) {
		position: absolute;
		left: 28px;
		bottom: 18px;
		transform: none;
	}

	.market_carousel :deep(.el-carousel__button) {
		width: 10px;
		height: 10px;
		border-radius: 50%;
		background: #fff;
		opacity: 0.8;
	}

	.hero_slide {
		height: 100%;
		padding: 36px;
		display: grid;
		grid-template-columns: minmax(240px, 0.9fr) minmax(260px, 1fr);
		gap: 18px;
		align-items: center;
		cursor: pointer;
		overflow: hidden;
	}

	.hero_slide.tone_red {
		background: linear-gradient(135deg, #ff4259 0%, #ff7c58 100%);
	}

	.hero_slide.tone_green {
		background: linear-gradient(135deg, #0f766e 0%, #45d0aa 100%);
	}

	.hero_slide.tone_blue {
		background: linear-gradient(135deg, #2563eb 0%, #7dd3fc 100%);
	}

	.hero_copy {
		position: relative;
		z-index: 1;
		color: #fff;
	}

	.hero_badge {
		width: fit-content;
		margin-bottom: 14px;
		padding: 6px 12px;
		border-radius: 999px;
		background: rgba(255, 255, 255, 0.22);
		font-size: 13px;
		font-weight: 900;
	}

	.hero_copy h2 {
		margin: 0;
		max-width: 420px;
		font-size: 36px;
		line-height: 1.16;
		font-weight: 900;
		letter-spacing: 0.5px;
	}

	.hero_copy p {
		margin: 14px 0 22px;
		max-width: 430px;
		font-size: 15px;
		line-height: 1.7;
		font-weight: 700;
		opacity: 0.92;
	}

	.hero_copy span {
		display: inline-flex;
		padding: 10px 16px;
		border-radius: 999px;
		background: #fff;
		color: #e72335;
		font-weight: 900;
	}

	.hero_visual {
		position: relative;
		height: 270px;
		border-radius: 26px;
		overflow: hidden;
		background: rgba(255, 255, 255, 0.24);
		box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.26), 0 24px 48px rgba(40, 20, 20, 0.18);
		transform: rotate(-3deg);
	}

	.hero_visual :deep(.el-image),
	.hero_visual :deep(img) {
		width: 100%;
		height: 100%;
		display: block;
	}

	.hero_placeholder {
		height: 100%;
		display: flex;
		align-items: center;
		justify-content: center;
		color: rgba(255, 255, 255, 0.9);
		font-size: 42px;
		font-weight: 900;
		letter-spacing: 8px;
	}

	.market_promo_panel {
		padding: 0;
		display: grid;
		gap: 14px;
		border: 0;
		background: transparent;
		box-shadow: none;
	}

	.promo_card {
		min-height: 86px;
		padding: 18px 16px;
		border-radius: 18px;
		display: flex;
		align-items: center;
		justify-content: space-between;
		cursor: pointer;
		overflow: hidden;
		transition: transform 0.18s ease, box-shadow 0.18s ease;
	}

	.promo_card:hover {
		transform: translateY(-3px);
		box-shadow: 0 18px 32px rgba(37, 47, 63, 0.13);
	}

	.promo_card strong,
	.promo_card span {
		display: block;
	}

	.promo_card strong {
		font-size: 17px;
		font-weight: 900;
	}

	.promo_card span {
		margin-top: 6px;
		font-size: 12px;
		font-weight: 700;
		opacity: 0.72;
	}

	.promo_card i {
		font-style: normal;
		font-size: 36px;
		font-weight: 900;
		opacity: 0.28;
	}

	.promo_green {
		background: linear-gradient(135deg, #dcfce7, #f0fdf4);
		color: #15803d;
	}

	.promo_purple {
		background: linear-gradient(135deg, #ede9fe, #faf5ff);
		color: #7c3aed;
	}

	.promo_blue {
		background: linear-gradient(135deg, #dbeafe, #f0f9ff);
		color: #0284c7;
	}

	.promo_orange {
		background: linear-gradient(135deg, #ffedd5, #fff7ed);
		color: #ea580c;
	}

	.market_quickbar {
		margin-top: 16px;
		padding: 12px 16px;
		border-radius: 18px;
		display: flex;
		align-items: center;
		gap: 10px;
		flex-wrap: wrap;
	}

	.quick_title {
		margin-right: 4px;
		color: #e72335;
		font-size: 16px;
		font-weight: 900;
	}

	.market_quickbar button {
		border: 1px solid #e5ece9;
		border-radius: 999px;
		padding: 6px 12px;
		background: #fff;
		color: #42524d;
		cursor: pointer;
		font-weight: 700;
		transition: all 0.18s ease;
	}

	.market_quickbar button:hover {
		border-color: #ff8a3d;
		color: #e72335;
		background: #fff7ed;
	}

	.market_goods_section {
		margin-top: 16px;
		padding: 18px;
		border-radius: 22px;
	}

	.section_head {
		margin-bottom: 16px;
		display: flex;
		align-items: flex-end;
		justify-content: space-between;
		gap: 16px;
	}

	.section_head h3 {
		margin: 0;
		color: var(--market-ink);
		font-size: 24px;
		font-weight: 900;
	}

	.section_head p {
		margin: 6px 0 0;
		color: var(--market-muted);
		font-size: 13px;
		font-weight: 600;
	}

	.section_sort {
		display: flex;
		gap: 8px;
	}

	.section_sort :deep(.el-select) {
		width: 116px;
	}

	@media (max-width: 1280px) {
		.market_header {
			grid-template-columns: 1fr;
		}

		.market_actions {
			justify-content: flex-start;
		}

		.market_hero {
			grid-template-columns: 220px minmax(0, 1fr);
		}

		.market_promo_panel {
			grid-column: 1 / -1;
			grid-template-columns: repeat(4, minmax(0, 1fr));
		}
	}

	@media (max-width: 980px) {
		.market_home {
			padding: 12px;
			border-radius: 18px;
		}

		.market_search {
			height: auto;
			grid-template-columns: 1fr;
		}

		.market_hero {
			grid-template-columns: 1fr;
		}

		.market_category_panel {
			min-height: auto;
		}

		.market_carousel {
			height: 340px;
		}

		.hero_slide {
			grid-template-columns: 1fr;
			padding: 24px;
		}

		.hero_visual {
			display: none;
		}

		.market_promo_panel {
			grid-template-columns: repeat(2, minmax(0, 1fr));
		}

		.section_head {
			align-items: stretch;
			flex-direction: column;
		}
	}

	@media (max-width: 620px) {
		.market_title {
			font-size: 22px;
		}

		.market_carousel {
			height: 300px;
		}

		.hero_copy h2 {
			font-size: 27px;
		}

		.market_promo_panel {
			grid-template-columns: 1fr;
		}

		.section_sort {
			flex-direction: column;
		}

		.section_sort :deep(.el-select) {
			width: 100%;
		}
	}

	.goods_grid {
		margin-top: 8px;
	}
	.goods_card {
		cursor: pointer;
		border-radius: 14px;
		overflow: hidden;
		border: 1px solid #d9e4ef;
		background: linear-gradient(180deg, #ffffff 0%, #f7fafc 100%);
		transition: transform 0.2s ease, box-shadow 0.2s ease;
	}
	.goods_card:hover {
		transform: translateY(-2px);
		box-shadow: 0 10px 22px rgba(31, 45, 61, 0.12);
	}
	.goods_cover_empty {
		height: 160px;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #8a94a6;
		background: #edf2f7;
	}
	.goods_meta {
		padding: 12px 4px 6px;
		min-height: 102px;
		display: flex;
		flex-direction: column;
	}
	.goods_title {
		color: #1f2d3d;
		font-weight: 700;
		font-size: 14px;
		line-height: 1.45;
		height: 42px;
		overflow: hidden;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
	}
	.goods_sub {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-top: 8px;
	}
	.goods_sub_right {
		display: flex;
		align-items: center;
		gap: 8px;
	}
	.goods_price {
		color: #c2410c;
		font-weight: 800;
		font-size: 22px;
		line-height: 1;
		letter-spacing: 0.3px;
	}
	.goods_stock {
		color: #5f6b7a;
		font-size: 12px;
	}
	.goods_like_count {
		color: #2c7a7b;
		font-size: 12px;
		font-weight: 700;
	}
	.goods_feedback_row {
		margin-top: 8px;
		display: flex;
		justify-content: flex-end;
	}
	.goods_like_btn {
		min-width: 78px;
	}
	.goods_seller {
		margin-top: auto;
		padding-top: 8px;
		display: flex;
		align-items: center;
		justify-content: flex-end;
		gap: 6px;
	}
	.seller_badge {
		padding: 2px 8px;
		border-radius: 999px;
		background: #e8f3ff;
		color: #2a5f99;
		font-size: 11px;
		line-height: 18px;
	}
	.seller_name {
		max-width: 120px;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #3a4554;
		font-size: 12px;
		font-weight: 600;
	}
	
	// 操作盒子
	.list_search_view {
		margin: 0 0 20px;
		display: flex;
		justify-content: space-between;
		flex-wrap: wrap;
		// 搜索盒子
		.search_form {
			display: flex;
			align-items: center;
			order: 2;
			// 子盒子
			.search_view {
				margin: 0 10px 0 0;
				display: flex;
				align-items: center;
				// 搜索label
				.search_label {
					margin: 0 10px 0 0;
					color: #fff;
					background: none;
					font-weight: 500;
					display: inline-block;
					width: auto;
					font-size: 14px;
					line-height: 40px;
					text-align: right;
					min-width: 100px;
					height: 40px;
				}
				// 搜索item
				.search_box {
					display: inline-block;
					width: auto;
					// 输入框
					:deep(.search_inp) {
						border: 1px solid rgba(0, 0, 0, 0.1);
						border-radius: 4px;
						padding: 0 10px;
						color: #fff;
						background: rgba(0, 0, 0, 0.1);
						width: auto;
						line-height: 34px;
						box-sizing: border-box;
						//去掉默认样式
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
			// 搜索按钮盒子
			.search_btn_view {
				width: 20%;
				display: flex;
				padding: 0 20px;
				// 搜索按钮
				.search_btn {
					border: 1px solid #357ebd;
					cursor: pointer;
					border-radius: 4px;
					padding: 0 24px;
					color: #fff;
					background: rgba(66, 139, 202, 0.45);
					width: auto;
					font-size: 14px;
					height: 36px;
				}
				// 搜索按钮-悬浮
				.search_btn:hover {
					border: 1px solid #357ebd;
					background: rgba(66, 139, 202, 0.45);
				}
			}
		}
		//头部按钮盒子
		.btn_view {
			margin: 0;
			display: flex;
			// 其他
			:deep(.el-button--default){
				border: 1px solid #ccc;
				cursor: pointer;
				border-radius: 3px;
				padding: 0 24px;
				margin: 0 10px 0 0;
				outline: none;
				color: #fff;
				background: rgba(222, 222, 222, 0.55);
				width: auto;
				font-size: 14px;
				height: 36px;
			}
			// 其他-悬浮
			:deep(.el-button--default:hover){
				background: rgba(222, 222, 222, 0.45);
			}
			// 新增
			:deep(.el-button--success){
				border: 1px solid #357ebd;
				cursor: pointer;
				border-radius: 3px;
				padding: 0 24px;
				margin: 0 10px 0 0;
				outline: none;
				color: #fff;
				background: rgba(66, 139, 202, 0.45);
				width: auto;
				font-size: 14px;
				height: 36px;
			}
			// 新增-悬浮
			:deep(.el-button--success:hover){
				background: rgba(66, 139, 202, 0.35);
			}
			// 修改
			:deep(.el-button--primary){
				border: 1px solid #4cae4c;
				cursor: pointer;
				border-radius: 3px;
				padding: 0 24px;
				margin: 0 10px 0 0;
				outline: none;
				color: #fff;
				background: rgba(92, 184, 92, 0.55);
				width: auto;
				font-size: 14px;
				height: 36px;
			}
			// 修改-悬浮
			:deep(.el-button--primary:hover){
				background: rgba(92, 184, 92, 0.45);
			}
			// 详情
			:deep(.el-button--info){
				border: 1px solid #46b8da;
				cursor: pointer;
				border-radius: 3px;
				padding: 0 24px;
				margin: 0 10px 0 0;
				outline: none;
				color: #fff;
				background: rgba(91, 192, 222, 0.45);
				width: auto;
				font-size: 14px;
				height: 36px;
			}
			// 详情-悬浮
			:deep(.el-button--info:hover){
				background: rgba(91, 192, 222, 0.35);
			}
			// 删除
			:deep(.el-button--danger){
				border: 1px solid #d43f3a;
				cursor: pointer;
				border-radius: 3px;
				padding: 0 24px;
				margin: 0 10px 0 0;
				outline: none;
				color: #fff;
				background: rgba(217, 83, 79, 0.55);
				width: auto;
				font-size: 14px;
				height: 36px;
			}
			// 删除-悬浮
			:deep(.el-button--danger:hover){
				background: rgba(217, 83, 79, 0.45);
			}
			// 统计
			:deep(.el-button--warning){
				border: 1px solid #eea236;
				cursor: pointer;
				border-radius: 3px;
				padding: 0 24px;
				margin: 0 10px 0 0;
				outline: none;
				color: #fff;
				background: rgba(240, 173, 78, 0.55);
				width: auto;
				font-size: 14px;
				height: 36px;
			}
			// 统计-悬浮
			:deep(.el-button--warning:hover){
				background: rgba(240, 173, 78, 0.45);
			}
		}
	}
	// 表格样式
	.el-table {
		border-radius: 0px;
		padding: 0;
		background: rgba(0, 0, 0, 0.25);
		width: 100%;
		border-color: rgba(254, 182, 203, 0.5);
		border-width: 1px 0 0 1px;
		border-style: solid;
		:deep(.el-table__header-wrapper) {
			thead {
				color: #fff;
				font-weight: 500;
				width: 100%;
				tr {
					background: rgba(0, 0, 0, 0.1);
					th {
						padding: 4px 0;
						background: none;
						border-color: rgba(254, 182, 203, 0.5);
						border-width: 0 0px 1px 0;
						border-style: solid;
						text-align: left;
						.cell {
							padding: 0 10px;
							word-wrap: normal;
							word-break: break-all;
							white-space: normal;
							font-weight: bold;
							display: inline-block;
							vertical-align: middle;
							width: 100%;
							line-height: 24px;
							position: relative;
							text-overflow: ellipsis;
						}
					}
				}
			}
		}
		:deep(.el-table__body-wrapper) {
			tbody {
				width: 100%;
				tr {
					background: none;
					td {
						padding: 6px 0;
						color: #eee;
						background: none;
						border-color: #d2d2d2;
						border-width: 0 0px 0px 0;
						border-style: solid;
						text-align: left;
						.cell {
							padding: 0 10px;
							overflow: hidden;
							word-break: break-all;
							white-space: normal;
							line-height: 24px;
							text-overflow: ellipsis;
							// 编辑
							.el-button--primary {
								border: 1px solid #d58512;
								cursor: pointer;
								border-radius: 4px;
								padding: 5px 10px;
								margin: 0 6px 6px 0;
								color: #fff;
								background: rgba(240, 173, 78, 0.45);
								width: auto;
								font-size: 12px;
								height: auto;
							}
							// 编辑-悬浮
							.el-button--primary:hover {
							}
							// 详情
							.el-button--info {
								border: 1px solid #357ebd;
								cursor: pointer;
								border-radius: 3px;
								padding: 5px 10px;
								margin: 0 6px 6px 0;
								color: #fff;
								background: rgba(66, 139, 202, 0.55);
								width: auto;
								font-size: 12px;
								height: auto;
							}
							// 详情-悬浮
							.el-button--info:hover {
							}
							// 删除
							.el-button--danger {
								border: 1px solid #ac2925;
								cursor: pointer;
								border-radius: 3px;
								padding: 5px 10px;
								margin: 0 6px 6px 0;
								color: #fff;
								background: rgba(217, 83, 79, 0.45);
								width: auto;
								font-size: 12px;
								height: auto;
							}
							// 删除-悬浮
							.el-button--danger:hover {
							}
							// 跨表
							.el-button--success {
								border: 1px solid #ccc;
								cursor: pointer;
								border-radius: 3px;
								padding: 5px 10px;
								margin: 0 6px 6px 0;
								color: #fff;
								background: rgba(222, 222, 222, 0.55);
								width: auto;
								font-size: 12px;
								height: 24px;
							}
							// 跨表-悬浮
							.el-button--success:hover {
							}
							// 操作
							.el-button--warning {
								border: 1px solid #4cae4c;
								cursor: pointer;
								border-radius: 3px;
								padding: 5px 10px;
								margin: 0 6px 6px 0;
								color: #fff;
								background: rgba(92, 184, 92, 0.55);
								width: auto;
								font-size: 12px;
								height: auto;
							}
							// 操作-悬浮
							.el-button--warning:hover {
							}
						}
					}
				}
				tr.el-table__row--striped {
					td {
						background: rgba(0, 0, 0, 0.10);
					}
				}
				tr:hover {
					td {
						padding: 6px 0;
						color: #fff;
						background: rgba(0, 0, 0, 0.10);
						border-color: #d2d2d2;
						border-width: 0 0px 0px 0;
						border-style: solid;
						text-align: left;
					}
				}
			}
		}
	}
	// 分页器
	.el-pagination {
		// 总页码
		:deep(.el-pagination__total) {
			margin: 0 10px 0 0;
			color: #666;
			font-weight: 400;
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 28px;
			height: 28px;
		}
		// 上一页
		:deep(.btn-prev) {
			border: none;
			border-radius: 0px;
			padding: 0 5px;
			margin: 0 5px;
			color: #fff;
			background: none;
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 26px;
			min-width: 35px;
			height: 26px;
		}
		// 下一页
		:deep(.btn-next) {
			border: none;
			border-radius: 0px;
			padding: 0 5px;
			margin: 0 5px;
			color: #fff;
			background: none;
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 26px;
			min-width: 35px;
			height: 26px;
		}
		// 上一页禁用
		:deep(.btn-prev:disabled) {
			border: none;
			cursor: not-allowed;
			border-radius: 0px;
			padding: 0 5px;
			margin: 0 5px;
			color: #fff;
			background: none;
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 26px;
			height: 26px;
		}
		// 下一页禁用
		:deep(.btn-next:disabled) {
			border: none;
			cursor: not-allowed;
			border-radius: 0px;
			padding: 0 5px;
			margin: 0 5px;
			color: #fff;
			background: none;
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 26px;
			height: 26px;
		}
		// 页码
		:deep(.el-pager) {
			padding: 0;
			margin: 0;
			display: inline-block;
			vertical-align: top;
			// 数字
			.number {
				cursor: pointer;
				border: 1px solid rgba(255, 255, 255, 0.3);
				padding: 0 4px;
				margin: 0 5px;
				color: #fff;
				display: inline-block;
				vertical-align: top;
				font-size: 13px;
				line-height: 26px;
				border-radius: 0px;
				background: none;
				text-align: center;
				min-width: 30px;
				height: 26px;
			}
			// 数字悬浮
			.number:hover {
				cursor: pointer;
				border: 1px solid rgba(0, 0, 0, 0.05);
				padding: 0 4px;
				margin: 0 5px;
				color: #fff;
				display: inline-block;
				vertical-align: top;
				font-size: 13px;
				line-height: 26px;
				border-radius: 0px;
				background: rgba(0, 0, 0, 0.25);
				text-align: center;
				min-width: 30px;
				height: 26px;
			}
			// 选中
			.number.is-active {
				cursor: default;
				border: 1px solid rgba(0, 0, 0, 0.05);
				padding: 0 4px;
				margin: 0 5px;
				color: #fff;
				display: inline-block;
				vertical-align: top;
				font-size: 13px;
				line-height: 26px;
				border-radius: 0px;
				background: rgba(0, 0, 0, 0.25);
				text-align: center;
				min-width: 30px;
				height: 26px;
			}
		}
		// sizes
		:deep(.el-pagination__sizes) {
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 28px;
			height: 28px;
			.el-select {
				border: 1px solid #DCDFE6;
				cursor: pointer;
				padding: 0;
				color: #606266;
				display: inline-block;
				font-size: 13px;
				line-height: 28px;
				border-radius: 3px;
				outline: 0;
				background: #FFF;
				width: 100%;
				text-align: center;
				height: 28px;
			}
		}
		// 跳页
		:deep(.el-pagination__jump) {
			margin: 0 0 0 24px;
			color: #606266;
			display: inline-block;
			vertical-align: top;
			font-size: 13px;
			line-height: 28px;
			height: 28px;
			// 输入框
			.el-input {
				border: 1px solid #DCDFE6;
				cursor: pointer;
				padding: 0 3px;
				color: #606266;
				display: inline-block;
				font-size: 14px;
				line-height: 28px;
				border-radius: 3px;
				outline: 0;
				background: #FFF;
				width: 100%;
				text-align: center;
				height: 28px;
				//去掉默认样式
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

	/* Modern market layout overrides */
	.goods-page {
		min-height: calc(100vh - 120px);
		padding: 20px 22px 30px !important;
		background:
			linear-gradient(135deg, rgba(17, 94, 89, 0.08), rgba(245, 158, 11, 0.08)),
			#f7f8f5;
		border-radius: 18px;
	}

	.goods-page .list_search_view {
		position: sticky;
		top: 0;
		z-index: 5;
		margin: 0 0 18px !important;
		padding: 14px;
		display: grid !important;
		grid-template-columns: minmax(0, 1fr) auto;
		gap: 12px;
		align-items: stretch;
		border: 1px solid rgba(15, 118, 110, 0.16);
		border-radius: 18px;
		background: rgba(255, 255, 255, 0.9);
		box-shadow: 0 8px 24px rgba(37, 47, 63, 0.06);
	}

	.goods-page .goods_search_form {
		order: 0 !important;
		width: 100%;
		min-width: 0;
		padding: 0 !important;
		display: grid !important;
		grid-template-columns: repeat(6, minmax(148px, 1fr)) auto;
		gap: 10px !important;
		align-items: end !important;
		background: transparent !important;
		border: 0 !important;
		box-shadow: none !important;
	}

	.goods-page .goods_search_form .search_view {
		min-width: 0 !important;
		margin: 0 !important;
		padding: 7px 10px 9px;
		display: flex !important;
		flex-direction: column;
		align-items: stretch !important;
		gap: 5px !important;
		border: 1px solid #dfe9e5;
		border-radius: 14px;
		background: #fbfdfb;
		transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
	}

	.goods-page .goods_search_form .search_view:hover {
		border-color: #6db7a8;
		box-shadow: 0 8px 18px rgba(15, 118, 110, 0.08);
		transform: translateY(-1px);
	}

	.goods-page .goods_search_form .search_label {
		min-width: 0 !important;
		height: auto !important;
		margin: 0 !important;
		color: #47615b !important;
		font-size: 12px !important;
		font-weight: 700 !important;
		line-height: 1.2 !important;
		text-align: left !important;
	}

	.goods-page .goods_search_form .search_box {
		width: 100% !important;
		display: block !important;
	}

	.goods-page .goods_search_form :deep(.search_inp) {
		width: 100% !important;
		min-width: 0;
		padding: 0 !important;
		border: 0 !important;
		background: transparent !important;
		color: #17231f !important;
	}

	.goods-page .goods_search_form :deep(.el-input__wrapper),
	.goods-page .goods_search_form :deep(.el-select__wrapper) {
		min-height: 34px;
		padding: 0 2px !important;
		background: transparent !important;
		border: 0 !important;
		border-radius: 0 !important;
		box-shadow: none !important;
	}

	.goods-page .goods_search_form :deep(.el-input__inner) {
		color: #17231f;
		font-weight: 600;
	}

	.goods-page .goods_search_form :deep(.el-input__inner::placeholder) {
		color: #93a39e;
		font-weight: 500;
	}

	.goods-page .goods_search_form .search_btn_view {
		width: auto !important;
		padding: 0 !important;
		display: flex !important;
		align-items: stretch;
		gap: 8px;
	}

	.goods-page .goods_search_form .search_btn {
		height: 52px !important;
		min-width: 76px;
		margin: 0 !important;
		padding: 0 18px !important;
		border-radius: 14px !important;
		font-weight: 800 !important;
		letter-spacing: 0 !important;
		transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
	}

	.goods-page .goods_search_form .search_btn.el-button--primary {
		border: 1px solid #0f766e !important;
		background: linear-gradient(135deg, #0f766e, #14b8a6) !important;
		color: #fff !important;
		box-shadow: 0 10px 20px rgba(15, 118, 110, 0.22) !important;
	}

	.goods-page .goods_search_form .search_btn.el-button--default {
		border: 1px solid #d7e4df !important;
		background: #ffffff !important;
		color: #52635f !important;
		box-shadow: none !important;
	}

	.goods-page .goods_search_form .search_btn:hover {
		transform: translateY(-1px);
		box-shadow: 0 12px 24px rgba(15, 118, 110, 0.18) !important;
	}

	.goods-page .goods_toolbar {
		margin: 0 !important;
		padding: 0 !important;
		display: flex !important;
		align-items: stretch;
		gap: 8px;
		background: transparent !important;
		border: 0 !important;
		box-shadow: none !important;
	}

	.goods-page .goods_toolbar :deep(.el-button) {
		height: 52px !important;
		min-width: 76px;
		margin: 0 !important;
		padding: 0 18px !important;
		border-radius: 14px !important;
		font-weight: 800 !important;
	}

	.goods-page .goods_toolbar :deep(.el-button--success) {
		border: 1px solid #f59e0b !important;
		background: #fffbeb !important;
		color: #a16207 !important;
	}

	.goods-page .goods_toolbar :deep(.el-button--info) {
		border: 1px solid #b8c8c2 !important;
		background: #f8faf9 !important;
		color: #33443f !important;
	}

	.goods-page .goods_grid {
		margin-top: 4px !important;
	}

	.goods-page .goods_grid :deep(.el-col) {
		margin-bottom: 20px;
		content-visibility: auto;
		contain-intrinsic-size: 360px;
	}

	.goods-page .goods_card {
		height: 100%;
		border: 1px solid rgba(15, 118, 110, 0.14) !important;
		border-radius: 16px !important;
		background: #ffffff !important;
		box-shadow: 0 8px 20px rgba(37, 47, 63, 0.06);
		contain: layout paint;
		transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
	}

	.goods-page .goods_card:hover {
		transform: translateY(-2px);
		border-color: rgba(15, 118, 110, 0.36) !important;
		box-shadow: 0 12px 24px rgba(37, 47, 63, 0.1);
	}

	.goods-page .goods_card :deep(.el-card__body) {
		height: 100%;
		padding: 12px;
		display: flex;
		flex-direction: column;
	}

	.goods-page .goods_cover {
		position: relative;
		overflow: hidden;
		border-radius: 12px;
		background: #edf5f2;
		aspect-ratio: 16 / 9;
	}

	.goods-page .goods_cover :deep(.el-image) {
		width: 100% !important;
		height: 100% !important;
		display: block;
	}

	.goods-page .goods_cover :deep(img) {
		transition: transform 0.18s ease;
	}

	.goods-page .goods_card:hover .goods_cover :deep(img) {
		transform: scale(1.02);
	}

	.goods-page .goods_cover_empty {
		height: 100% !important;
		color: #6b7f79;
		background: linear-gradient(135deg, #e6f3ef, #fff7e6);
		font-weight: 700;
	}

	.goods-page .goods_meta {
		min-height: 150px;
		padding: 12px 4px 2px;
	}

	.goods-page .goods_title {
		height: 44px;
		color: #17231f;
		font-size: 15px;
		font-weight: 800;
		line-height: 1.45;
	}

	.goods-page .goods_tags {
		min-height: 24px;
		margin-top: 8px;
		display: flex;
		gap: 6px;
		flex-wrap: wrap;
		overflow: hidden;
	}

	.goods-page .goods_tag {
		max-width: 48%;
		padding: 3px 8px;
		border-radius: 999px;
		background: #e6f5f2;
		color: #0f766e;
		font-size: 11px;
		font-weight: 700;
		line-height: 16px;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.goods-page .goods_tag.muted {
		background: #fff3d6;
		color: #a16207;
	}

	.goods-page .goods_sub {
		margin-top: 10px;
	}
	.goods-page .goods_sub_right {
		gap: 6px;
	}

	.goods-page .goods_price {
		color: #d35400;
		font-size: 24px;
		font-weight: 900;
	}

	.goods-page .goods_stock {
		padding: 4px 8px;
		border-radius: 999px;
		background: #f3f6f4;
		color: #667772;
		font-weight: 700;
	}
	.goods-page .goods_like_count {
		padding: 4px 8px;
		border-radius: 999px;
		background: #edf7f5;
		color: #0f766e;
		font-weight: 700;
	}
	.goods-page .goods_feedback_row {
		margin-top: 8px;
	}
	.goods-page .goods_feedback_row :deep(.goods_like_btn) {
		border-radius: 10px;
		font-weight: 700;
	}

	.goods-page .goods_seller {
		padding-top: 12px;
		justify-content: space-between;
		border-top: 1px solid #edf1ef;
	}

	.goods-page .seller_badge {
		background: #edf7f5;
		color: #0f766e;
		font-weight: 800;
	}

	.goods-page .seller_name {
		color: #52635f;
	}

	.goods-page .el-table {
		border: 1px solid #dfe9e5 !important;
		border-radius: 14px !important;
		overflow: hidden;
		background: #fff !important;
	}

	.goods-page .el-table :deep(th.el-table__cell) {
		background: #edf7f5 !important;
		color: #17231f !important;
	}

	.goods-page .el-table :deep(td.el-table__cell) {
		color: #34443f !important;
		background: #fff !important;
	}

	.goods-page .el-table :deep(.el-table__row:hover td.el-table__cell) {
		background: #f7fbfa !important;
	}

	.goods-page .el-pagination {
		margin-top: 8px !important;
	}

	.goods-page .el-pagination :deep(.number),
	.goods-page .el-pagination :deep(.btn-prev),
	.goods-page .el-pagination :deep(.btn-next) {
		border-radius: 10px !important;
		background: #fff !important;
		color: #52635f !important;
		border: 1px solid #dfe9e5 !important;
	}

	.goods-page .el-pagination :deep(.number.is-active) {
		background: #0f766e !important;
		color: #fff !important;
		border-color: #0f766e !important;
	}

	@media (max-width: 1440px) {
		.goods-page .goods_search_form {
			grid-template-columns: repeat(3, minmax(180px, 1fr)) auto;
		}
	}

	@media (max-width: 900px) {
		.goods-page {
			padding: 14px !important;
		}

		.goods-page .list_search_view {
			position: static;
			grid-template-columns: 1fr;
		}

		.goods-page .goods_search_form {
			grid-template-columns: 1fr;
		}

		.goods-page .goods_search_form .search_btn_view,
		.goods-page .goods_toolbar {
			width: 100% !important;
		}

		.goods-page .goods_search_form .search_btn,
		.goods-page .goods_toolbar :deep(.el-button) {
			flex: 1;
		}
	}

	:global(#app) .goods-page .goods_search_form .search_box .search_inp,
	:global(#app) .goods-page .goods_search_form .search_box .el-input,
	:global(#app) .goods-page .goods_search_form .search_box .el-select {
		width: 100% !important;
		border: 0 !important;
		background: transparent !important;
		padding: 0 !important;
		color: #17231f !important;
	}

	:global(#app) .goods-page .goods_search_form .search_box .search_inp .el-input__wrapper,
	:global(#app) .goods-page .goods_search_form .search_box .search_inp .el-select__wrapper,
	:global(#app) .goods-page .goods_search_form .search_box .el-input__wrapper,
	:global(#app) .goods-page .goods_search_form .search_box .el-select__wrapper {
		min-height: 34px !important;
		padding: 0 2px !important;
		background: transparent !important;
		border: 0 !important;
		border-radius: 0 !important;
		box-shadow: none !important;
	}

	:global(#app) .goods-page .goods_toolbar .el-button {
		margin: 0 !important;
		border-radius: 14px !important;
		box-shadow: none !important;
	}
</style>
