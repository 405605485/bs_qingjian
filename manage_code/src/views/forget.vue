<template>
	<div class="candy-forget">
		<div class="bubbles">
			<span v-for="i in 8" :key="i" class="bubble" :style="bubbleStyle(i)"></span>
		</div>

		<div class="forget-card">
			<div class="card-ribbon"></div>
			<div class="card-body">
				<div class="logo-icon">🔐</div>
				<h1 class="card-title">
					{{ pageType == 1 ? '找回密码' : pageType == 2 ? '输入密保' : '重置密码' }}
				</h1>
				<p class="card-subtitle">校园二手交易平台密码找回</p>

				<el-form :model="forgetForm" class="forget-form">
					<div class="step-bar">
						<div class="step" :class="{ active: pageType >= 1 }">
							<span class="step-dot">1</span>
							<span class="step-text">找回密码</span>
						</div>
						<div class="step-line" :class="{ filled: pageType >= 2 }"></div>
						<div class="step" :class="{ active: pageType >= 2 }">
							<span class="step-dot">2</span>
							<span class="step-text">输入密保</span>
						</div>
						<div class="step-line" :class="{ filled: pageType >= 3 }"></div>
						<div class="step" :class="{ active: pageType >= 3 }">
							<span class="step-dot">3</span>
							<span class="step-text">重置密码</span>
						</div>
					</div>
				</el-form>

				<button type="button" class="candy-btn candy-btn-ghost" @click="$router.push('/login')">
					返回登录
				</button>
			</div>
		</div>
	</div>
</template>
<script setup>
	import { ref } from 'vue'

	const pageType = ref(1)
	const forgetForm = ref({})

	const bubbleStyle = (i) => {
		const size = 20 + (i * 9) % 40
		const left = ((i * 21) % 85) + 7
		const delay = (i * 0.6) % 5
		const dur = 10 + (i * 2) % 8
		const colors = ['rgba(139,92,246,0.1)', 'rgba(244,114,182,0.08)', 'rgba(56,189,248,0.08)']
		return { width: size + 'px', height: size + 'px', left: left + '%', animationDelay: delay + 's', animationDuration: dur + 's', background: colors[i % colors.length] }
	}
</script>

<style lang="scss" scoped>
	.candy-forget {
		position: relative; min-height: 100vh;
		display: flex; align-items: center; justify-content: center;
		padding: 24px; background: var(--app-bg-gradient);
		background-attachment: fixed; overflow: hidden;
	}

	.bubbles { position: fixed; inset: 0; pointer-events: none; overflow: hidden; z-index: 0; }
	.bubble {
		position: absolute; bottom: -80px; border-radius: 50%;
		animation: float-up linear infinite; opacity: 0.7;
	}
	@keyframes float-up {
		0%   { transform: translateY(0) scale(1); opacity: 0.7; }
		50%  { opacity: 1; }
		100% { transform: translateY(-110vh) scale(0.6); opacity: 0; }
	}

	.forget-card {
		position: relative; z-index: 1;
		width: min(480px, 92vw);
		border-radius: var(--app-radius-lg);
		background: var(--app-card-bg);
		box-shadow: var(--app-shadow-lg);
		border: 2px solid var(--app-border);
		overflow: hidden;
		animation: card-pop 0.6s var(--app-bounce) both;
	}
	@keyframes card-pop {
		0%   { opacity: 0; transform: translateY(40px) scale(0.92); }
		100% { opacity: 1; transform: translateY(0) scale(1); }
	}

	.card-ribbon { height: 6px; background: var(--app-gradient); }
	.card-body { padding: 36px 32px 28px; text-align: center; }

	.logo-icon { font-size: 44px; margin-bottom: 8px; animation: bounce-icon 2s ease-in-out infinite; }
	@keyframes bounce-icon {
		0%, 100% { transform: translateY(0); }
		50% { transform: translateY(-8px); }
	}

	.card-title {
		margin: 0 0 4px; font-size: 22px; font-weight: 800;
		background: var(--app-gradient); -webkit-background-clip: text;
		-webkit-text-fill-color: transparent; background-clip: text;
	}
	.card-subtitle { margin: 0 0 28px; font-size: 13px; color: var(--app-text-muted); font-weight: 500; }

	.forget-form { margin-bottom: 20px; }

	.step-bar {
		display: flex; align-items: center; justify-content: center;
		gap: 0; padding: 8px 0;
	}
	.step {
		display: flex; flex-direction: column; align-items: center; gap: 6px;
		padding: 0 12px;
	}
	.step-dot {
		width: 36px; height: 36px; border-radius: 50%;
		display: flex; align-items: center; justify-content: center;
		font-weight: 700; font-size: 14px;
		background: var(--app-primary-light); color: var(--app-text-muted);
		border: 2px solid var(--app-border); transition: var(--app-transition);
	}
	.step.active .step-dot {
		background: var(--app-gradient); color: #fff; border-color: transparent;
		box-shadow: 0 4px 12px var(--app-primary-glow);
	}
	.step-text { font-size: 12px; font-weight: 600; color: var(--app-text-muted); }
	.step.active .step-text { color: var(--app-primary); }

	.step-line {
		width: 48px; height: 3px; border-radius: 3px;
		background: var(--app-border); transition: var(--app-transition-soft);
		margin-bottom: 20px;
	}
	.step-line.filled { background: var(--app-gradient); }

	.candy-btn {
		width: 100%; height: 44px; border: none;
		border-radius: var(--app-radius-sm); font-size: 14px;
		font-weight: 700; cursor: pointer; transition: var(--app-transition);
	}
	.candy-btn:active { transform: scale(0.96); }
	.candy-btn-ghost {
		background: transparent; color: var(--app-primary);
		border: 2px solid var(--app-border);
	}
	.candy-btn-ghost:hover {
		border-color: var(--app-primary);
		background: var(--app-primary-light);
		transform: translateY(-2px);
	}

	@media (max-width: 768px) {
		.candy-forget { padding: 16px; }
		.card-body { padding: 28px 20px 24px; }
		.card-title { font-size: 18px; }
	}
</style>
