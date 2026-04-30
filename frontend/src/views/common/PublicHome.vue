<template>
  <div class="public-home">
    <header class="hero-nav">
      <div class="hero-nav-inner">
        <div class="brand"><span class="dot"></span>工大青年街综合服务平台</div>
        <nav class="links">
          <router-link to="/" class="link active">首页</router-link>
          <router-link to="/forum" class="link">论坛</router-link>
          <router-link to="/merchant" class="link">商户</router-link>
          <router-link to="/register" class="link">注册</router-link>
          <router-link to="/login" class="link btn">登录</router-link>
        </nav>
      </div>
    </header>

    <section class="hero-full">
      <el-carousel height="100vh" trigger="click" :interval="4500">
        <el-carousel-item v-for="b in displayBanners" :key="b.id || b.title">
          <a :href="b.link_url || '#'" target="_blank" rel="noreferrer" class="slide">
            <img :src="b.image_url" :alt="b.title" @error="onBannerError" />
            <div class="mask">
              <div class="content">
                <p class="kicker">HIT YOUTH STREET</p>
                <h1>{{ b.title }}</h1>
                <p class="desc">让学习服务、生活商户与校园互动在一个平台完成，真正可浏览、可参与、可预约。</p>
                <div class="actions">
                  <router-link to="/forum" class="cta solid">进入论坛</router-link>
                  <router-link to="/merchant" class="cta ghost">浏览商户</router-link>
                </div>
              </div>
              <div class="stats">
                <article><strong>{{ overview.announcements.length }}</strong><span>校园公告</span></article>
                <article><strong>{{ overview.forumPosts.length }}</strong><span>论坛热帖</span></article>
                <article><strong>{{ overview.merchants.length }}</strong><span>在线商户</span></article>
              </div>
            </div>
          </a>
        </el-carousel-item>
      </el-carousel>
    </section>

    <main class="after-hero">
      <section class="strip">
        <div class="strip-inner">
          <router-link to="/forum" class="mini">论坛广场</router-link>
          <router-link to="/merchant" class="mini">青年街商户</router-link>
          <router-link to="/login" class="mini">统一登录入口</router-link>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, reactive } from 'vue'
import http from '../../api/http'

const overview = reactive({ banners: [], announcements: [], forumPosts: [], merchants: [] })
const campusBanner = '/home-campus.png'

const fallbackBanners = [
  {
    id: 'f1',
    title: '工大青年街春季活动周',
    image_url: campusBanner,
    link_url: '#',
  },
  {
    id: 'f2',
    title: '校园生活服务与学习支持',
    image_url: 'https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=2000&q=80',
    link_url: '#',
  },
]

const displayBanners = computed(() => {
  const list = overview.banners?.length ? overview.banners : fallbackBanners
  return list.map((b) => {
    const image = String(b.image_url || '')
    if (image.includes('photo-1491553895911-0055eca6402d') || String(b.title || '').includes('春季活动')) {
      return { ...b, image_url: campusBanner }
    }
    return b
  })
})

const onBannerError = (event) => {
  if (event?.target) {
    event.target.src = campusBanner
  }
}

const load = async () => {
  const res = await http.get('/home/overview')
  Object.assign(overview, res.data || {})
}

load()
</script>

<style scoped>
.public-home {
  min-height: 100vh;
  background: #0b1519;
}

.hero-nav {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  z-index: 20;
  background: linear-gradient(180deg, rgba(5, 17, 19, 0.6) 0%, rgba(5, 17, 19, 0.08) 100%);
}

.hero-nav-inner {
  max-width: 1240px;
  margin: 0 auto;
  padding: 16px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand {
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
}

.dot {
  width: 11px;
  height: 11px;
  border-radius: 50%;
  background: #14b8a6;
  box-shadow: 0 0 0 4px rgba(20, 184, 166, 0.25);
}

.links {
  display: flex;
  align-items: center;
  gap: 12px;
  white-space: nowrap;
}

.link {
  color: rgba(255, 255, 255, 0.92);
  text-decoration: none;
  padding: 6px 10px;
  border-radius: 999px;
}

.link.active,
.link:hover {
  background: rgba(255, 255, 255, 0.16);
}

.link.btn {
  background: rgba(14, 140, 116, 0.9);
}

.hero-full {
  position: relative;
  overflow: hidden;
}

.hero-full :deep(.el-carousel),
.hero-full :deep(.el-carousel__container) {
  height: 100svh !important;
  min-height: 680px;
}

.hero-full :deep(.el-carousel__indicators--horizontal) {
  bottom: 18px;
}

.hero-full :deep(.el-carousel__button) {
  width: 26px;
  height: 4px;
  border-radius: 999px;
  opacity: 0.75;
}

.slide {
  display: block;
  width: 100%;
  height: 100%;
  position: relative;
}

.slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(7, 18, 22, 0.32) 0%, rgba(7, 18, 22, 0.72) 70%, rgba(7, 18, 22, 0.9) 100%);
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 0 28px 40px;
}

.content {
  color: #fff;
  max-width: 900px;
}

.kicker {
  margin: 0 0 12px;
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.88);
}

h1 {
  margin: 0;
  font-size: 52px;
  line-height: 1.16;
}

.desc {
  margin: 14px 0 0;
  font-size: 17px;
  line-height: 1.75;
  color: rgba(255, 255, 255, 0.92);
}

.actions {
  margin-top: 16px;
  display: flex;
  gap: 10px;
}

.cta {
  text-decoration: none;
  border-radius: 10px;
  padding: 10px 16px;
  font-weight: 600;
}

.cta.solid {
  background: linear-gradient(130deg, #0e8c74 0%, #0a6c58 100%);
  color: #fff;
}

.cta.ghost {
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.7);
}

.stats {
  width: 360px;
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
}

.stats article {
  background: rgba(9, 24, 26, 0.52);
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 10px;
  padding: 10px 12px;
  color: #fff;
}

.stats strong {
  display: block;
  font-size: 24px;
}

.stats span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.86);
}

.after-hero {
  background: #0c171b;
}

.strip {
  max-width: 1240px;
  margin: 0 auto;
  padding: 18px 16px 30px;
}

.strip-inner {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.mini {
  text-decoration: none;
  color: #d7efea;
  border: 1px solid rgba(158, 202, 191, 0.38);
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(16, 38, 41, 0.7);
}

</style>
