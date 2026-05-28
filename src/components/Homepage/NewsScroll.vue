<template>
  <div class="news-scroll-section">
    <div
            class="news-scroll"
            ref="scrollRef"
            @mouseenter="stopScroll"
            @mouseleave="startScroll"
    >
      <div class="news-track" ref="trackRef">
        <div
                class="news-card"
                v-for="item in showList"
                :key="item.id"
                @click="handleClick(item)"
        >
          <div class="news-card-inner">
            <!-- 新闻封面图（无图时用默认图） -->
            <div class="news-image">
              <img
                      :src="getDefaultImage(item.category)"
                      :alt="item.title"
                      loading="lazy"
              />
            </div>
            <!-- 新闻内容 -->
            <div class="news-content">
              <div class="title">{{ item.title }}</div>
              <div class="summary">{{ item.summary }}</div>
              <div class="meta">
                <span class="category">{{ item.category }}</span>
                <span class="time">{{ formatTime(item.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const scrollRef = ref(null)
const trackRef = ref(null)
const newsList = ref([])
const speed = ref(1.2)
let animationId = null

// 接口请求（适配你返回的 data 格式）
async function fetchNews() {
  try {
    const res = await fetch('/api/news?page=1&limit=10')
    const result = await res.json()
    console.log('新闻加载成功', result)
    if (result.success && result.data) {
      newsList.value = result.data
      // 无缝滚动：复制一份接在后面
      newsList.value = [...newsList.value, ...newsList.value]
    }
  } catch (err) {
    console.error('新闻加载失败', err)
  }
}

// 自动滚动
function startScroll() {
  if (!trackRef.value || !scrollRef.value) return
  const maxScroll = trackRef.value.scrollWidth / 2

  function animate() {
    if (scrollRef.value.scrollLeft >= maxScroll) {
      scrollRef.value.scrollLeft = 0
    } else {
      scrollRef.value.scrollLeft += speed.value
    }
    animationId = requestAnimationFrame(animate)
  }
  animate()
}

function stopScroll() {
  if (animationId) cancelAnimationFrame(animationId)
}

// 点击跳转
function handleClick(item) {
  if (item.url) {
    window.open(item.url, '_blank')
  }
}

// 时间格式化（适配你接口的 createdAt）
function formatTime(timeStr) {
  if (!timeStr) return ''
  return timeStr.slice(0, 10) + ' ' + timeStr.slice(11, 16)
}

// 根据分类获取默认图（企业级分类图）
function getDefaultImage(category) {
  const categoryMap = {
    Economy: 'https://picsum.photos/id/180/320/160', // 经济
    Tech: 'https://picsum.photos/id/1/320/160',      // 科技
    Politics: 'https://picsum.photos/id/20/320/160', // 政治
    Business: 'https://picsum.photos/id/28/320/160', // 商业
    Sports: 'https://picsum.photos/id/42/320/160',   // 体育
    Entertainment: 'https://picsum.photos/id/96/320/160' // 娱乐
  }
  return categoryMap[category] || 'https://picsum.photos/320/160'
}

const showList = computed(() => newsList.value)

onMounted(async () => {
  await fetchNews()
  setTimeout(startScroll, 800)
})

onUnmounted(stopScroll)
</script>

<style scoped lang="scss">
.news-scroll-section {
  width: 100%;
}
.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #1d2129;
}

/* 滚动容器 */
.news-scroll {
  width: 100%;
  overflow: hidden;
  background: #fff;
  border-radius: 16px;
  border: 1px solid #e8eef6;
  padding: 12px 0;
}
.news-track {
  display: flex;
  gap: 16px;
  padding: 0 16px;
}

/* 卡片宽度固定，不会被撑得很长 */
.news-card {
  flex-shrink: 0;
  width: 320px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
  }
}
.news-card-inner {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid #e8eef6;
  height: 260px;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;

  .news-card:hover & {
    box-shadow: 0 8px 20px rgba(0, 43, 92, 0.12);
  }
}

/* 新闻封面图 */
.news-image {
  width: 100%;
  height: 140px;
  overflow: hidden;
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s ease;
  }
  .news-card:hover & img {
    transform: scale(1.05);
  }
}

/* 新闻内容 */
.news-content {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.title {
  font-size: 16px;
  font-weight: 600;
  line-height: 1.4;
  color: #1d2129;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.summary {
  font-size: 13px;
  line-height: 1.5;
  color: #86909c;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.meta {
  margin-top: auto;
  font-size: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #c9cdd4;
  .category {
    padding: 2px 8px;
    background: #f2f3f5;
    border-radius: 4px;
    color: #4e5969;
  }
}
</style>