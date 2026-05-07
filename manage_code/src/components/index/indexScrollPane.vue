<template>
	<el-scrollbar ref="scrollContainer" :vertical="false" class="scroll-container" @wheel="handleScroll">
		<slot />
	</el-scrollbar>
</template>

<script>
	const tagAndTagSpacing = 4 // tagAndTagSpacing

	export default {
		name: 'ScrollPane',
		data() {
			return {
				left: 0
			}
		},
		computed: {
			scrollWrapper() {
				const scrollbar = this.$refs.scrollContainer
				return scrollbar?.wrapRef?.value || scrollbar?.wrapRef || scrollbar?.$el?.querySelector('.el-scrollbar__wrap') || scrollbar
			}
		},
		methods: {
			handleScroll(e) {
				const $scrollWrapper = this.scrollWrapper
				const canScrollX = $scrollWrapper && $scrollWrapper.scrollWidth > $scrollWrapper.clientWidth
				if (!canScrollX) return
				const rawDelta = Math.abs(e.deltaY) > Math.abs(e.deltaX) ? e.deltaY : e.deltaX
				const unit = e.deltaMode === 1 ? 16 : e.deltaMode === 2 ? window.innerHeight : 1
				$scrollWrapper.scrollLeft = $scrollWrapper.scrollLeft + rawDelta * unit
				e.preventDefault()
			},
			moveToTarget(currentTag) {
				const $container = this.$refs.scrollContainer.$el
				const $containerWidth = $container.offsetWidth
				const $scrollWrapper = this.scrollWrapper
				const tagList = this.$parent.$refs.tag

				let firstTag = null
				let lastTag = null

				// find first tag and last tag
				if (tagList.length > 0) {
					firstTag = tagList[0]
					lastTag = tagList[tagList.length - 1]
				}

				if (firstTag === currentTag) {
					$scrollWrapper.scrollLeft = 0
				} else if (lastTag === currentTag) {
					$scrollWrapper.scrollLeft = $scrollWrapper.scrollWidth - $containerWidth
				} else {
					// find preTag and nextTag
					const currentIndex = tagList.findIndex(item => item === currentTag)
					const prevTag = tagList[currentIndex - 1]
					const nextTag = tagList[currentIndex + 1]

					// the tag's offsetLeft after of nextTag
					const afterNextTagOffsetLeft = nextTag.$el.offsetLeft + nextTag.$el.offsetWidth + tagAndTagSpacing

					// the tag's offsetLeft before of prevTag
					const beforePrevTagOffsetLeft = prevTag.$el.offsetLeft - tagAndTagSpacing

					if (afterNextTagOffsetLeft > $scrollWrapper.scrollLeft + $containerWidth) {
						$scrollWrapper.scrollLeft = afterNextTagOffsetLeft - $containerWidth
					} else if (beforePrevTagOffsetLeft < $scrollWrapper.scrollLeft) {
						$scrollWrapper.scrollLeft = beforePrevTagOffsetLeft
					}
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.scroll-container {
		overflow: hidden;
		white-space: nowrap;
		width: 100%;
		position: relative;

		:deep(.el-scrollbar__bar) {
			bottom: 0px;
		}

		:deep(.el-scrollbar__wrap) {
			height: 57px;
		}
	}

	@media (max-width: 768px) {
		.scroll-container {
			:deep(.el-scrollbar__wrap) {
				height: 51px;
			}
		}
	}
</style>
