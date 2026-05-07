<template>
	<div id="tags-view-container" class="tags-view-container">
		<scroll-pane ref="scrollPane" class="tags-view-wrapper">
			<router-link v-for="tag in visitedViews" ref="tag" :key="tag.path" :class="isActive(tag)?'active':''"
				:to="{ path: tag.path, query: tag.query, fullPath: tag.fullPath }" tag="span" class="tags-view-item"
				@click.middle.native="closeSelectedTag(tag)" @contextmenu.prevent.native="openMenu(tag,$event)">
				{{ tag.name }}
				<el-icon class="el-icon-close" v-if="!tag.meta.affix" @click.prevent.stop="closeSelectedTag(tag)">
					<Close />
				</el-icon>
			</router-link>
		</scroll-pane>
		<ul v-show="visible" :style="{left:left+'px',top:top+'px'}" class="contextmenu">
			<li v-if="!(selectedTag.meta&&selectedTag.meta.affix)" @click="closeSelectedTag(selectedTag)">关闭</li>
			<li @click="closeAllTags(selectedTag)">关闭全部</li>
		</ul>
	</div>
</template>

<script>
	import ScrollPane from './indexScrollPane'
	import { useStore } from 'vuex'

	export default {
		components: { ScrollPane },
		data() {
			return { visible: false, top: 0, left: 0, selectedTag: {}, affixTags: [] }
		},
		computed: {
			visitedViews() { return this.$store.state.visitedViews },
			routes() { return this.$store.state.routes }
		},
		watch: {
			$route() { this.addTags(); this.moveToCurrentTag() },
			visible(value) {
				if (value) document.body.addEventListener('click', this.closeMenu)
				else document.body.removeEventListener('click', this.closeMenu)
			}
		},
		mounted() {
			this.$store.dispatch('updateSideMenus')
			this.initTags()
			this.addTags()
		},
		methods: {
			isActive(route) { return route.path === this.$route.path },
			filterAffixTags(routes, basePath = '/') {
				let tags = []
				routes.forEach(route => {
					if (route.meta && route.meta.affix) {
						tags.push({ fullPath: '/', path: '/', name: route.name, meta: { ...route.meta } })
					}
					if (route.children) {
						const tempTags = this.filterAffixTags(route.children, route.path)
						if (tempTags.length >= 1) tags = [...tags, ...tempTags]
					}
				})
				return tags
			},
			initTags() {
				const affixTags = this.affixTags = this.filterAffixTags(this.routes)
				for (const tag of affixTags) {
					if (tag.name) this.$store.dispatch('addVisitedView', tag)
				}
			},
			addTags() {
				const { name } = this.$route
				if (name) this.$store.dispatch('addView', this.$route)
				return false
			},
			moveToCurrentTag() {
				const tags = this.$refs.tag
				this.$nextTick(() => {
					for (const tag of tags) {
						if (tag.to.path === this.$route.path) {
							this.$refs.scrollPane.moveToTarget(tag)
							if (tag.to.fullPath !== this.$route.fullPath) this.$store.dispatch('updateVisitedView', this.$route)
							break
						}
					}
				})
			},
			closeSelectedTag(view) {
				this.$store.dispatch('delView', view).then(({ visitedViews }) => {
					if (this.isActive(view)) this.toLastView(visitedViews, view)
				})
			},
			closeAllTags(view) {
				this.$store.dispatch('delAllViews').then(({ visitedViews }) => {
					if (this.affixTags.some(tag => tag.path === view.path)) return
					this.toLastView(visitedViews, view)
				})
			},
			toLastView(visitedViews, view) {
				const latestView = visitedViews.slice(-1)[0]
				if (latestView.name == '首页') { this.$router.push('/'); return false }
				if (latestView) { this.$router.push(latestView) }
				else {
					if (view.name === '首页') this.$router.replace({ path: '/redirect' + view.fullPath })
					else this.$router.push('/')
				}
			},
			openMenu(tag, e) {
				const menuMinWidth = 105
				const offsetLeft = this.$el.getBoundingClientRect().left
				const offsetWidth = this.$el.offsetWidth
				const maxLeft = offsetWidth - menuMinWidth
				const left = e.clientX - offsetLeft + 15
				this.left = left > maxLeft ? maxLeft : left
				this.top = 36
				this.visible = true
				this.selectedTag = tag
			},
			closeMenu() { this.visible = false }
		}
	}
</script>

<style lang="scss" scoped>
	.tags-view-container {
		padding: 0;
		margin: 80px 24px 0 24px;
		background: transparent;
		width: calc(100% - 48px);
		height: 46px;

		.tags-view-wrapper {
			border: 2px solid var(--app-border);
			border-radius: var(--app-radius);
			background: var(--app-card-bg);
			box-shadow: var(--app-shadow-sm);

			.tags-view-item {
				cursor: pointer;
				border: none;
				padding: 0 14px;
				margin: 6px 3px 0;
				color: var(--app-text-regular);
				background: var(--app-primary-light);
				display: inline-flex;
				align-items: center;
				height: 30px;
				border-radius: var(--app-radius-pill);
				transition: all 0.3s var(--app-bounce);
				font-weight: 600;
				font-size: 13px;

				&:first-of-type { margin-left: 8px; }
				&:last-of-type { margin-right: 8px; }

				&:hover {
					background: var(--app-border-light);
					color: var(--app-primary);
					transform: translateY(-1px);
				}

				&.active {
					background: var(--app-gradient);
					color: #fff;
					font-weight: 700;
					box-shadow: 0 3px 10px var(--app-primary-glow);
					transform: scale(1.02);

					&::before {
						content: '';
						background: #fff;
						display: inline-block;
						width: 6px; height: 6px;
						border-radius: 50%;
						position: relative;
						margin-right: 6px;
						animation: dot-pulse 1.5s ease-in-out infinite;
					}
				}
			}
		}

		.contextmenu {
			border-radius: var(--app-radius);
			padding: 8px;
			box-shadow: var(--app-shadow-lg);
			margin: 0; z-index: 3000;
			color: var(--app-text-main);
			list-style-type: none;
			background: var(--app-card-bg);
			border: 2px solid var(--app-border);
			font-weight: 600;
			font-size: 13px;
			position: absolute;

			li {
				cursor: pointer;
				padding: 8px 16px; margin: 0;
				border-radius: var(--app-radius-sm);
				transition: all 0.25s var(--app-bounce);

				&:hover {
					color: var(--app-primary);
					background: var(--app-primary-light);
					transform: translateX(3px);
				}
			}
		}
	}

	@keyframes dot-pulse {
		0%, 100% { opacity: 1; transform: scale(1); }
		50% { opacity: 0.5; transform: scale(0.7); }
	}

	@media (max-width: 768px) {
		.tags-view-container {
			margin: 74px 16px 0;
			width: calc(100% - 32px);
			height: 44px;
		}
	}
</style>

<style lang="scss">
	a { text-decoration-line: none; }
	.tags-view-wrapper {
		display: flex;
		justify-content: flex-start;

		.tags-view-item {
			.el-icon-close {
				width: 14px; height: 14px;
				vertical-align: 2px;
				border-radius: 50%;
				text-align: center;
				transition: all 0.3s var(--app-bounce);
				transform-origin: 100% 50%;
				margin-right: -4px;
				margin-left: 6px;

				&:before { transform: scale(.6); display: inline-block; vertical-align: -3px; }
				&:hover {
					background: var(--app-accent);
					color: #fff;
					transform: scale(1.2) rotate(90deg);
				}
			}
		}
	}
</style>
