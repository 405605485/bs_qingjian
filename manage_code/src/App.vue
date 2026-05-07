<template>
	<router-view v-slot="{ Component }">
		<transition name="candy-bounce" mode="out-in">
			<component :is="Component" />
		</transition>
	</router-view>
</template>
<script setup>
	import * as echarts from "echarts";
	import { provide } from "vue";
	provide("echarts", echarts);
	provide("baseUrl", process.env.VUE_APP_BASE_API)

	const debounce = (fn) => {
		let timer = null;
		return function() {
			let context = this;
			let args = arguments;
			if (timer) cancelAnimationFrame(timer);
			timer = requestAnimationFrame(() => fn.apply(context, args));
		}
	}
	const _ResizeObserver = window.ResizeObserver;
	window.ResizeObserver = class ResizeObserver extends _ResizeObserver {
		constructor(callback) {
			callback = debounce(callback);
			super(callback);
		}
	}
</script>
<style lang="scss">
	:root {
		/* ---- SmartGov palette ---- */
		--app-primary: #2f4673;
		--app-primary-hover: #22365d;
		--app-primary-light: #eef1f7;
		--app-primary-glow: rgba(47, 70, 115, 0.2);
		--app-accent: #c9ab52;
		--app-accent-light: #f8f3e4;
		--app-gradient: linear-gradient(135deg, #405682 0%, #2f4673 100%);
		--app-gradient-soft: linear-gradient(135deg, #eef2fb 0%, #e8edf7 100%);

		--app-success: #2f8f62;
		--app-success-light: #eaf7f0;
		--app-warning: #c9ab52;
		--app-warning-light: #faf4e5;
		--app-danger: #d95b5b;
		--app-danger-light: #fdeeee;

		--app-bg: #f4f5f9;
		--app-bg-gradient: linear-gradient(180deg, #f6f7fb 0%, #f1f3f8 100%);
		--app-card-bg: #ffffff;
		--app-text-main: #101828;
		--app-text-regular: #344054;
		--app-text-muted: #667085;

		--app-border: #dbe2ee;
		--app-border-light: #edf1f7;

		--app-shadow-sm: 0 2px 10px rgba(16, 24, 40, 0.06);
		--app-shadow: 0 8px 20px rgba(16, 24, 40, 0.08);
		--app-shadow-lg: 0 16px 36px rgba(16, 24, 40, 0.12);
		--app-shadow-glow: 0 0 0 1px rgba(47, 70, 115, 0.08), 0 12px 24px rgba(47, 70, 115, 0.12);

		--app-radius-sm: 10px;
		--app-radius: 16px;
		--app-radius-lg: 24px;
		--app-radius-pill: 999px;

		--app-bounce: cubic-bezier(0.34, 1.56, 0.64, 1);
		--app-ease: cubic-bezier(0.4, 0, 0.2, 1);
		--app-transition: transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.3s cubic-bezier(0.34, 1.56, 0.64, 1), border-color 0.3s cubic-bezier(0.34, 1.56, 0.64, 1), color 0.3s cubic-bezier(0.34, 1.56, 0.64, 1), background-color 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
		--app-transition-soft: box-shadow 0.25s cubic-bezier(0.4, 0, 0.2, 1), border-color 0.25s cubic-bezier(0.4, 0, 0.2, 1), color 0.25s cubic-bezier(0.4, 0, 0.2, 1), background-color 0.25s cubic-bezier(0.4, 0, 0.2, 1);

		/* ---- Element Plus ---- */
		--el-color-primary: #2f4673;
		--el-color-primary-light-3: #5b6f95;
		--el-color-primary-light-5: #7d8ead;
		--el-color-primary-light-7: #a5b0c5;
		--el-color-primary-light-8: #c4cad8;
		--el-color-primary-light-9: #e9edf4;
		--el-color-primary-dark-2: #22365d;
		--el-color-success: #2f8f62;
		--el-color-warning: #c9ab52;
		--el-color-danger: #d95b5b;
		--el-border-radius-base: 10px;
		--el-border-radius-round: 16px;
		--el-box-shadow: 0 10px 24px rgba(16, 24, 40, 0.1);
		--el-box-shadow-light: 0 2px 8px rgba(16, 24, 40, 0.06);
		--el-border-color: #dbe2ee;
		--el-border-color-light: #edf1f7;
		--el-text-color-primary: #101828;
		--el-text-color-regular: #344054;
		--el-text-color-secondary: #667085;
		--el-fill-color-blank: #ffffff;
		--el-bg-color: #ffffff;
		--el-bg-color-page: #f4f5f9;
		--el-transition-duration: 0.3s;
	}

	html, body, #app {
		min-height: 100%;
		margin: 0;
		padding: 0;
	}

	body {
		background: var(--app-bg-gradient);
		color: var(--app-text-main);
		font-family: "Nunito", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "PingFang SC", "Microsoft YaHei", sans-serif;
		-webkit-font-smoothing: antialiased;
		-moz-osx-font-smoothing: grayscale;
	}

	* { box-sizing: border-box; }

	/* ---- Bouncy page transition ---- */
	.candy-bounce-enter-active {
		transition: opacity 0.35s var(--app-ease), transform 0.4s var(--app-bounce);
	}
	.candy-bounce-leave-active {
		transition: opacity 0.2s var(--app-ease), transform 0.2s var(--app-ease);
	}
	.candy-bounce-enter-from {
		opacity: 0;
		transform: translateY(24px) scale(0.97);
	}
	.candy-bounce-leave-to {
		opacity: 0;
		transform: translateY(-12px) scale(0.98);
	}

	/* ---- Keep-alive child bounce ---- */
	.el-zoom-in-top-enter-active {
		transition: opacity 0.35s var(--app-ease), transform 0.4s var(--app-bounce) !important;
	}
	.el-zoom-in-top-leave-active {
		transition: opacity 0.18s var(--app-ease), transform 0.18s var(--app-ease) !important;
	}
	.el-zoom-in-top-enter-from {
		opacity: 0 !important;
		transform: translateY(16px) scale(0.98) !important;
	}
	.el-zoom-in-top-leave-to {
		opacity: 0 !important;
		transform: translateY(-8px) scale(0.99) !important;
	}

	/* ---- Overlay ---- */
	.el-overlay {
		background-color: rgba(15, 23, 42, 0.25) !important;
	}

	/* ---- Dialog / Drawer / MessageBox ---- */
	.el-dialog,
	.el-drawer,
	.el-message-box {
		border-radius: var(--app-radius-lg) !important;
		background: var(--app-card-bg) !important;
		box-shadow: var(--app-shadow-lg) !important;
		border: 2px solid var(--app-border) !important;
		overflow: hidden;
	}

	.el-dialog__header,
	.el-drawer__header,
	.el-message-box__header {
		padding: 20px 24px 14px !important;
		margin: 0 !important;
		border-bottom: 2px solid var(--app-border) !important;
		background: linear-gradient(135deg, var(--app-primary-light) 0%, var(--app-accent-light) 100%) !important;
	}

	.el-dialog__title,
	.el-drawer__title,
	.el-message-box__title {
		color: var(--app-text-main) !important;
		font-size: 17px !important;
		font-weight: 700 !important;
	}

	.el-dialog__headerbtn .el-dialog__close,
	.el-drawer__close-btn,
	.el-message-box__headerbtn .el-message-box__close {
		color: var(--app-text-muted) !important;
		font-size: 18px;
		transition: var(--app-transition);
	}
	.el-dialog__headerbtn:hover .el-dialog__close {
		color: var(--app-accent) !important;
		transform: rotate(90deg) scale(1.15);
	}

	.el-dialog__body,
	.el-drawer__body,
	.el-message-box__content {
		padding: 24px !important;
		color: var(--app-text-regular) !important;
		background: var(--app-card-bg) !important;
	}

	.el-dialog__footer,
	.el-message-box__btns {
		padding: 14px 24px !important;
		border-top: 2px solid var(--app-border) !important;
		background: var(--app-primary-light) !important;
	}

	/* ---- Input / Select / Textarea ---- */
	.el-input__wrapper,
	.el-textarea__inner,
	.el-select__wrapper {
		border-radius: var(--app-radius-sm) !important;
		box-shadow: 0 0 0 2px var(--app-border) inset !important;
		transition: var(--app-transition-soft) !important;
		background: var(--app-card-bg) !important;
	}
	.el-input__wrapper:hover,
	.el-textarea__inner:hover,
	.el-select__wrapper:hover {
		box-shadow: 0 0 0 2px var(--app-primary) inset !important;
	}
	.el-input__wrapper.is-focus,
	.el-textarea__inner:focus,
	.el-select__wrapper.is-focused {
		box-shadow: 0 0 0 2px var(--app-primary) inset, 0 0 0 4px var(--app-primary-glow) !important;
	}

	/* ---- Normalize legacy formModel field skins ---- */
	.formModel_form .list_inp,
	.formModel_form .list_sel {
		background: transparent !important;
		border: none !important;
		padding: 0 !important;
	}

	.formModel_form .list_inp .el-input__wrapper,
	.formModel_form .list_sel .el-input__wrapper,
	.formModel_form .list_sel .el-select__wrapper,
	.formModel_form .list_sel .select-trigger .el-input__wrapper {
		border-radius: var(--app-radius-sm) !important;
		background: var(--app-card-bg) !important;
		box-shadow: 0 0 0 2px var(--app-border) inset !important;
		padding: 1px 11px !important;
	}

	.formModel_form .list_inp .el-input__wrapper:hover,
	.formModel_form .list_sel .el-input__wrapper:hover,
	.formModel_form .list_sel .el-select__wrapper:hover,
	.formModel_form .list_sel .select-trigger .el-input__wrapper:hover {
		box-shadow: 0 0 0 2px var(--app-primary) inset !important;
	}

	.formModel_form .list_inp .el-input__wrapper.is-focus,
	.formModel_form .list_sel .el-input__wrapper.is-focus,
	.formModel_form .list_sel .el-select__wrapper.is-focused,
	.formModel_form .list_sel .select-trigger .el-input__wrapper.is-focus {
		box-shadow: 0 0 0 2px var(--app-primary) inset, 0 0 0 4px var(--app-primary-glow) !important;
	}

	/* ---- Normalize legacy list/search input containers ---- */
	.list_inp,
	.list_sel,
	.search_inp,
	.search_sel,
	.list_search_view .search_form .search_box .el-input,
	.list_search_view .search_form .search_box .el-select {
		background: transparent !important;
		border: none !important;
		padding: 0 !important;
	}

	.list_inp .el-input__wrapper,
	.list_sel .el-input__wrapper,
	.list_sel .el-select__wrapper,
	.search_inp .el-input__wrapper,
	.search_sel .el-input__wrapper,
	.search_sel .el-select__wrapper,
	.list_search_view .search_form .search_box .el-input__wrapper,
	.list_search_view .search_form .search_box .el-select__wrapper {
		border-radius: var(--app-radius-sm) !important;
		background: var(--app-card-bg) !important;
		box-shadow: 0 0 0 2px var(--app-border) inset !important;
	}

	.list_inp .el-input__wrapper:hover,
	.list_sel .el-input__wrapper:hover,
	.list_sel .el-select__wrapper:hover,
	.search_inp .el-input__wrapper:hover,
	.search_sel .el-input__wrapper:hover,
	.search_sel .el-select__wrapper:hover,
	.list_search_view .search_form .search_box .el-input__wrapper:hover,
	.list_search_view .search_form .search_box .el-select__wrapper:hover {
		box-shadow: 0 0 0 2px var(--app-primary) inset !important;
	}

	.list_inp .el-input__wrapper.is-focus,
	.list_sel .el-input__wrapper.is-focus,
	.list_sel .el-select__wrapper.is-focused,
	.search_inp .el-input__wrapper.is-focus,
	.search_sel .el-input__wrapper.is-focus,
	.search_sel .el-select__wrapper.is-focused,
	.list_search_view .search_form .search_box .el-input__wrapper.is-focus,
	.list_search_view .search_form .search_box .el-select__wrapper.is-focused {
		box-shadow: 0 0 0 2px var(--app-primary) inset, 0 0 0 4px var(--app-primary-glow) !important;
	}

	/* ---- Improve text contrast in list toolbar status texts ---- */
	.list_search_view .btn_view span,
	.list_search_view .btn_view .checkout_tip {
		color: var(--app-text-regular) !important;
	}

	.list_search_view .btn_view .checkout_tip b,
	.list_search_view .btn_view .checkout_tip strong {
		color: var(--app-primary) !important;
		font-weight: 700;
	}

	/* 鐧诲綍/娉ㄥ唽椤?.input-group 鍐呯殑 el 缁勪欢涓嶈蛋鍏ㄥ眬杈规 */
	.input-group .el-input__wrapper,
	.input-group .el-select__wrapper,
	.input-group .el-input__wrapper:hover,
	.input-group .el-select__wrapper:hover,
	.input-group .el-input__wrapper.is-focus,
	.input-group .el-select__wrapper.is-focused {
		box-shadow: none !important;
		background: transparent !important;
		border: none !important;
		border-radius: 0 !important;
	}

	/* ---- Buttons ---- */
	.el-button {
		border-radius: var(--app-radius-sm) !important;
		font-weight: 600 !important;
		transition: var(--app-transition) !important;
		letter-spacing: 0.3px;
	}
	.el-button:active {
		transform: scale(0.96) !important;
	}

	.el-button--primary {
		border-color: transparent !important;
		background: var(--app-gradient) !important;
		box-shadow: 0 4px 12px var(--app-primary-glow) !important;
		color: #fff !important;
	}
	.el-button--primary:hover {
		transform: translateY(-2px) scale(1.02);
		box-shadow: 0 8px 24px var(--app-primary-glow), var(--app-shadow-glow) !important;
	}

	.el-button--success {
		background: var(--app-success) !important;
		border-color: transparent !important;
		box-shadow: 0 4px 12px rgba(47, 143, 98, 0.22) !important;
	}
	.el-button--success:hover {
		transform: translateY(-2px) scale(1.02);
		box-shadow: 0 8px 20px rgba(47, 143, 98, 0.3) !important;
	}

	.el-button--danger {
		background: var(--app-danger) !important;
		border-color: transparent !important;
		box-shadow: 0 4px 12px rgba(217, 91, 91, 0.22) !important;
	}
	.el-button--danger:hover {
		transform: translateY(-2px) scale(1.02);
		box-shadow: 0 8px 20px rgba(217, 91, 91, 0.3) !important;
	}

	.el-button--warning {
		background: var(--app-warning) !important;
		border-color: transparent !important;
		color: var(--app-text-main) !important;
	}
	.el-button--warning:hover {
		transform: translateY(-2px) scale(1.02);
	}

	/* ---- Message ---- */
	.el-message {
		border-radius: var(--app-radius) !important;
		border: 2px solid var(--app-border) !important;
		box-shadow: var(--app-shadow-lg) !important;
	}

	/* ---- FormModel btn box ---- */
	.formModel_btn_box {
		display: flex;
		width: 100%;
		justify-content: flex-end;
		align-items: center;
		gap: 12px;
		flex-wrap: wrap;
		margin-top: 24px;

		.formModel_cancel {
			border: 2px solid var(--app-border);
			cursor: pointer;
			border-radius: var(--app-radius-sm);
			padding: 0 24px;
			margin: 0;
			outline: none;
			color: var(--app-text-regular);
			background: var(--app-card-bg);
			font-size: 14px;
			font-weight: 600;
			height: 38px;
			transition: var(--app-transition);
		}
		.formModel_cancel:hover {
			border-color: var(--app-primary);
			color: var(--app-primary);
			transform: translateY(-2px);
			box-shadow: var(--app-shadow-sm);
		}
		.formModel_cancel:active { transform: scale(0.96); }

		.formModel_confirm {
			border: none;
			cursor: pointer;
			border-radius: var(--app-radius-sm);
			padding: 0 28px;
			margin: 0;
			outline: none;
			color: #fff;
			background: var(--app-gradient);
			font-size: 14px;
			font-weight: 600;
			height: 38px;
			box-shadow: 0 4px 12px var(--app-primary-glow);
			transition: var(--app-transition);
		}
		.formModel_confirm:hover {
			transform: translateY(-2px) scale(1.02);
			box-shadow: 0 8px 24px var(--app-primary-glow);
		}
		.formModel_confirm:active { transform: scale(0.96); }
	}

	/* ---- Scrollbar ---- */
	::-webkit-scrollbar { width: 6px; height: 6px; }
	::-webkit-scrollbar-track { background: transparent; }
	::-webkit-scrollbar-thumb {
		background: var(--app-border);
		border-radius: var(--app-radius-pill);
	}
	::-webkit-scrollbar-thumb:hover { background: var(--app-primary); }
</style>


