<template>
	<div class="top_view">
		<div class="top_left_view">
			<div class="fold_view" @click="toggleClick">
				<el-icon class="icons">
					<Fold v-if="!collapse" />
					<Expand v-else />
				</el-icon>
			</div>
		</div>

		<div class="projectTitle">🎓 校园二手交易平台</div>

		<div class="top_right_view">
			<div class="message_entry" :class="{ 'has-unread': unreadCount > 0 }" @click="messageCenterClick">
				<el-badge :value="unreadCount" :hidden="!unreadCount" :max="99">
					<el-icon><Bell /></el-icon>
				</el-badge>
			</div>
			<el-dropdown class="avatar-container right-menu-item" trigger="hover">
				<div class="avatar-wrapper">
					<img class="user-avatar" src="@/assets/img/avatar.png">
					<div class="nickname">{{ context?.$toolUtil.storageGet('adminName') }}</div>
					<el-icon class="el-icon--right"><ArrowDown /></el-icon>
				</div>
				<template #dropdown>
					<el-dropdown-menu>
						<el-dropdown-item v-if="role !== 'users'" @click="centerClick">
							🏠 个人中心
						</el-dropdown-item>
						<el-dropdown-item @click="updatepasswordClick">
							🔑 修改密码
						</el-dropdown-item>
						<el-dropdown-item @click="messageCenterClick">
							💌 消息中心
						</el-dropdown-item>
						<el-dropdown-item @click="onLogout">
							🚪 退出登录
						</el-dropdown-item>
					</el-dropdown-menu>
				</template>
			</el-dropdown>
		</div>

		<div class="top_gradient_line"></div>
	</div>
</template>

<script setup>
	import { defineEmits, getCurrentInstance, onBeforeUnmount, onMounted, ref, toRefs } from 'vue'
	import { useStore } from 'vuex'
	import { useRouter } from 'vue-router'

	const props = defineProps({ collapse: Boolean })
	const { collapse } = toRefs(props)

	const store = useStore()
	const router = useRouter()
	const context = getCurrentInstance()?.appContext.config.globalProperties
	const emit = defineEmits(['collapseChange'])
	const role = context?.$toolUtil.storageGet('sessionTable')
	const unreadCount = ref(0)
	let messageTimer = null
	const hasToken = () => !!context?.$toolUtil.storageGet('Token')

	const toggleClick = () => { emit('collapseChange') }

	const getSession = () => {
		const sessionTable = context?.$toolUtil.storageGet('sessionTable')
		if (!sessionTable) return
		context?.$http({ url: `${sessionTable}/session`, method: 'get' }).then((res) => {
			if (res?.data?.data?.id) context?.$toolUtil.storageSet('userid', res.data.data.id)
		}).catch(() => {})
	}

	const onLogout = () => {
		context?.$http({ url: 'auth/logout', method: 'post' }).catch(() => {}).finally(() => {
			store.dispatch('delAllCachedViews')
			store.dispatch('delAllVisitedViews')
			context?.$toolUtil.storageClear()
			router.replace({ name: 'login' })
		})
	}

	const centerClick = () => { router.push(`/${role}Center`) }
	const updatepasswordClick = () => { router.push('/updatepassword') }
	const messageCenterClick = () => { router.push('/message') }

	const getUnreadCount = () => {
		if (!hasToken()) {
			unreadCount.value = 0
			return
		}
		context?.$http({ url: 'message/unreadCount', method: 'get' }).then((res) => {
			unreadCount.value = Number(res?.data?.data || 0)
		}).catch(() => { unreadCount.value = 0 })
	}

	onMounted(() => {
		getSession()
		getUnreadCount()
		if (hasToken()) {
			messageTimer = setInterval(() => { getUnreadCount() }, 30000)
		}
	})

	onBeforeUnmount(() => {
		if (messageTimer) { clearInterval(messageTimer); messageTimer = null }
	})
</script>

<style lang="scss" scoped>
	.top_view {
		z-index: 20;
		display: flex;
		top: 0; left: 0;
		background: var(--app-card-bg);
		width: 100%;
		justify-content: space-between;
		align-items: center;
		position: fixed;
		height: 64px;
		padding: 0 24px;
		border-bottom: 2px solid var(--app-border);

		.top_gradient_line {
			position: absolute;
			bottom: -3px; left: 0; right: 0;
			height: 3px;
			background: var(--app-gradient);
			opacity: 0.6;
		}

		.top_left_view {
			display: flex; width: auto; align-items: center; height: 100%;

			.fold_view {
				width: 38px; height: 38px;
				display: flex; align-items: center; justify-content: center;
				border-radius: var(--app-radius-sm);
				background: var(--app-primary-light);
				border: 2px solid var(--app-border);
				cursor: pointer;
				transition: var(--app-transition);

				&:hover {
					background: var(--app-border-light);
					border-color: var(--app-primary);
					transform: scale(1.05);
				}

				.icons {
					color: var(--app-text-regular);
					font-size: 18px;
					transition: var(--app-transition);
				}
				&:hover .icons { color: var(--app-primary); }
			}
		}

		.projectTitle {
			padding: 0 20px; margin: 0;
			font-weight: 800; flex: 1;
			font-size: 20px;
			color: var(--app-text-main);
			letter-spacing: 0.5px;
		}

		.top_right_view {
			display: flex; gap: 14px; width: auto;
			justify-content: flex-end; height: 100%; align-items: center;

			.message_entry {
				width: 38px; height: 38px;
				display: flex; align-items: center; justify-content: center;
				border-radius: 50%;
				color: var(--app-text-regular);
				background: var(--app-primary-light);
				cursor: pointer;
				border: 2px solid var(--app-border);
				transition: var(--app-transition);

				&:hover {
					background: var(--app-border-light);
					color: var(--app-primary);
					border-color: var(--app-primary);
					transform: scale(1.08);
				}

				&.has-unread {
					animation: bell-shake 2s ease-in-out infinite;
				}

				.el-icon { font-size: 18px; }
			}

			.avatar-container {
				cursor: pointer; margin: 0;
				color: var(--app-text-main);
				display: flex; align-items: center; height: 100%;

				.avatar-wrapper {
					padding: 4px 14px 4px 4px;
					display: flex; position: relative;
					align-items: center;
					border-radius: var(--app-radius-pill);
					background: var(--app-primary-light);
					border: 2px solid var(--app-border);
					transition: var(--app-transition);

					&:hover {
						border-color: var(--app-primary);
						box-shadow: 0 0 0 4px var(--app-primary-glow);
						transform: translateY(-1px);
					}

					.user-avatar {
						cursor: pointer;
						border-radius: 50%;
						width: 32px; height: 32px;
						object-fit: cover;
						border: 2px solid var(--app-border);
						transition: var(--app-transition);
					}
					&:hover .user-avatar {
						border-color: var(--app-primary);
						box-shadow: 0 0 12px var(--app-primary-glow);
					}

					.nickname {
						cursor: pointer; margin: 0 8px 0 10px;
						color: var(--app-text-main);
						font-weight: 700; font-size: 14px;
					}

					.el-icon--right {
						color: var(--app-text-muted); margin-left: 2px;
					}
				}
			}
		}
	}

	@keyframes bell-shake {
		0%, 80%, 100% { transform: scale(1) rotate(0deg); }
		85% { transform: scale(1.08) rotate(8deg); }
		90% { transform: scale(1.08) rotate(-8deg); }
		95% { transform: scale(1.08) rotate(6deg); }
	}

	.el-dropdown-menu {
		background: var(--app-card-bg);
		min-width: 160px;
		border-radius: var(--app-radius);
		padding: 8px;
		box-shadow: var(--app-shadow-lg);
		border: 2px solid var(--app-border);

		:deep(.el-dropdown-menu__item) {
			color: var(--app-text-regular);
			background: none;
			border-radius: var(--app-radius-sm);
			font-weight: 600;
			margin-bottom: 2px;
			transition: all 0.3s var(--app-bounce);
		}

		:deep(.el-dropdown-menu__item:hover) {
			color: var(--app-primary);
			background: var(--app-primary-light);
			transform: translateX(3px);
		}
	}

	@media (max-width: 768px) {
		.top_view { height: 56px; padding: 0 16px; }
		.top_view .projectTitle { padding: 0 12px; font-size: 16px; }
		.top_view .top_right_view .avatar-container .avatar-wrapper { padding: 4px 8px; }
		.top_view .top_right_view .avatar-container .avatar-wrapper .nickname { display: none; }
		.top_view .top_right_view .avatar-container .avatar-wrapper .user-avatar { width: 28px; height: 28px; margin: 0; }
	}
</style>
