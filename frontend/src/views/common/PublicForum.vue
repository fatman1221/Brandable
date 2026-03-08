<template>
  <div class="public-forum">
    <header class="public-nav-shell">
      <div class="public-nav">
        <div class="public-brand">
          <span class="dot"></span>
          工大青年街论坛
        </div>
        <nav class="public-nav-links">
          <router-link to="/" class="public-nav-link">首页</router-link>
          <router-link to="/forum" class="public-nav-link" :class="{ active: route.path === '/forum' }">论坛</router-link>
          <router-link to="/merchant" class="public-nav-link">商户</router-link>
          <router-link to="/login" class="public-nav-link active">{{ auth.isAuthed ? "进入系统" : "登录" }}</router-link>
        </nav>
      </div>
    </header>

    <main class="forum-main">
      <section class="hero panel-card">
        <img class="hero-bg" src="https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=1800&q=80" alt="forum" />
        <div class="hero-mask">
          <p class="hero-kicker">Campus Community</p>
          <h1>在这里讨论课程、活动和青年街生活</h1>
          <p>支持公开浏览；登录后可发帖、评论、点赞、收藏，形成真实校园交流社区。</p>
          <div class="hero-actions">
            <el-button type="primary" @click="openCreate">{{ auth.isAuthed ? "发布帖子" : "登录后发布" }}</el-button>
            <router-link to="/login" class="ghost-link" v-if="!auth.isAuthed">先登录互动</router-link>
          </div>
        </div>
        <div class="hero-stats">
          <article><strong>{{ total }}</strong><span>帖子总量</span></article>
          <article><strong>{{ sections.length }}</strong><span>版块数量</span></article>
          <article><strong>{{ replies.length }}</strong><span>当前评论</span></article>
        </div>
      </section>

      <section class="workspace">
        <section class="left panel-card">
          <div class="filters">
            <el-select v-model="sectionId" style="width: 170px" @change="loadPosts(1)">
              <el-option label="全部版块" :value="0" />
              <el-option v-for="s in sections" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
            <el-select v-model="sortBy" style="width: 130px">
              <el-option label="最新" value="latest" />
              <el-option label="最热" value="hot" />
            </el-select>
            <el-input v-model="keyword" placeholder="搜索帖子标题或内容" clearable @change="loadPosts(1)" />
          </div>
          <div class="post-list">
            <article class="post-card" v-for="p in displayPosts" :key="p.id" :class="{ active: p.id === activeId }" @click="selectPost(p)">
              <h3>{{ p.title }}</h3>
              <p>{{ p.content }}</p>
              <div class="meta">{{ p.author }} · {{ p.reply_count || 0 }} 回复 · {{ p.like_count || 0 }} 点赞</div>
              <div class="ops" v-if="auth.isAuthed">
                <el-button size="small" text type="primary" @click.stop="toggleLike(p)">{{ Number(p.liked) > 0 ? "取消点赞" : "点赞" }}</el-button>
                <el-button size="small" text type="success" @click.stop="toggleFavorite(p)">{{ Number(p.favorited) > 0 ? "取消收藏" : "收藏" }}</el-button>
                <el-button size="small" text @click.stop="copyPostLink(p)">复制链接</el-button>
              </div>
            </article>
          </div>
          <div class="pager">
            <el-pagination
              background
              layout="prev, pager, next, total"
              :total="total"
              :page-size="pageSize"
              :current-page="page"
              @current-change="loadPosts"
            />
          </div>
        </section>

        <section class="right panel-card" v-if="activePost">
          <h2 class="detail-title">{{ activePost.title }}</h2>
          <p class="detail-meta">{{ activePost.author }} · {{ activePost.created_at }}</p>
          <p class="detail-content">{{ activePost.content }}</p>

          <h4 class="reply-title">评论区</h4>
          <div class="reply-list">
            <article class="reply-item" v-for="r in replies" :key="r.id">
              <div class="r-meta">{{ r.author }} · {{ r.created_at }}</div>
              <div class="r-content">{{ r.content }}</div>
            </article>
          </div>

          <div class="reply-box" v-if="auth.isAuthed">
            <el-input v-model="replyText" type="textarea" :rows="3" placeholder="写下你的观点..." />
            <div class="reply-actions">
              <el-button type="primary" @click="sendReply">发送评论</el-button>
            </div>
          </div>
          <div class="login-tip" v-else>
            评论、点赞、收藏需要先登录。
            <router-link to="/login">去登录</router-link>
          </div>
        </section>
      </section>
    </main>

    <el-dialog v-model="createVisible" title="发布帖子" width="560px">
      <el-form :model="createForm" label-width="70px">
        <el-form-item label="版块">
          <el-select v-model="createForm.sectionId" style="width: 100%">
            <el-option v-for="s in sections" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="createForm.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="createForm.content" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPost">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const sections = ref([])
const posts = ref([])
const replies = ref([])
const sectionId = ref(0)
const keyword = ref('')
const sortBy = ref('latest')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const activeId = ref(0)
const activePost = ref(null)
const replyText = ref('')

const createVisible = ref(false)
const createForm = reactive({ sectionId: 1, title: '', content: '' })
const displayPosts = computed(() => {
  const list = [...posts.value]
  if (sortBy.value === 'hot') {
    return list.sort((a, b) => Number(b.reply_count || 0) + Number(b.like_count || 0) - (Number(a.reply_count || 0) + Number(a.like_count || 0)))
  }
  return list.sort((a, b) => new Date(b.created_at || 0) - new Date(a.created_at || 0))
})

const loadSections = async () => {
  const res = await http.get('/forum/sections')
  sections.value = res.data || []
  if (!createForm.sectionId && sections.value.length) {
    createForm.sectionId = sections.value[0].id
  }
}

const loadPosts = async (targetPage = page.value) => {
  page.value = targetPage
  const res = await http.get('/forum/posts/page', {
    params: {
      sectionId: sectionId.value || null,
      keyword: keyword.value || null,
      page: page.value,
      pageSize: pageSize.value,
    },
  })
  posts.value = res.data.list || []
  total.value = res.data.total || 0
  if (posts.value.length) {
    const keep = posts.value.find((x) => x.id === activeId.value)
    await selectPost(keep || posts.value[0])
  } else {
    activeId.value = 0
    activePost.value = null
    replies.value = []
  }
}

const selectPost = async (post) => {
  activeId.value = post.id
  const [detail, r] = await Promise.all([http.get(`/forum/posts/${post.id}`), http.get(`/forum/posts/${post.id}/replies`)])
  activePost.value = detail.data
  replies.value = r.data || []
}

const ensureLogin = (message = '请先登录') => {
  if (auth.isAuthed) return true
  ElMessage.info(message)
  router.push('/login')
  return false
}

const openCreate = () => {
  if (!ensureLogin('登录后可发布帖子')) return
  createForm.title = ''
  createForm.content = ''
  if (sections.value.length && !createForm.sectionId) {
    createForm.sectionId = sections.value[0].id
  }
  createVisible.value = true
}

const submitPost = async () => {
  if (!ensureLogin()) return
  if (!createForm.sectionId || !createForm.title || !createForm.content) {
    ElMessage.warning('请填写完整信息')
    return
  }
  await http.post('/forum/posts', createForm)
  createVisible.value = false
  ElMessage.success('发布成功')
  await loadPosts(1)
}

const sendReply = async () => {
  if (!ensureLogin('登录后可评论')) return
  if (!activeId.value || !replyText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  await http.post(`/forum/posts/${activeId.value}/replies`, { content: replyText.value })
  replyText.value = ''
  const r = await http.get(`/forum/posts/${activeId.value}/replies`)
  replies.value = r.data || []
  const post = posts.value.find((x) => x.id === activeId.value)
  if (post) post.reply_count = Number(post.reply_count || 0) + 1
  ElMessage.success('评论成功')
}

const toggleLike = async (post) => {
  if (!ensureLogin('登录后可点赞')) return
  const res = await http.post(`/forum/posts/${post.id}/like`)
  post.liked = res.data.liked ? 1 : 0
  post.like_count = Number(post.like_count || 0) + (res.data.liked ? 1 : -1)
}

const toggleFavorite = async (post) => {
  if (!ensureLogin('登录后可收藏')) return
  const res = await http.post(`/forum/posts/${post.id}/favorite`)
  post.favorited = res.data.favorited ? 1 : 0
}

const copyPostLink = async (post) => {
  const link = `${window.location.origin}/forum?postId=${post.id}`
  try {
    await navigator.clipboard.writeText(link)
    ElMessage.success('帖子链接已复制')
  } catch {
    ElMessage.warning('复制失败，请手动复制地址栏链接')
  }
}

const init = async () => {
  await loadSections()
  await loadPosts(1)
}
init()
</script>

<style scoped>
.public-forum {
  min-height: 100vh;
}

.forum-main {
  max-width: var(--page-max);
  margin: 16px auto 0;
  padding: 0 14px 24px;
  display: grid;
  gap: 12px;
}

.hero {
  position: relative;
  overflow: hidden;
  padding: 0;
  border-radius: 16px;
}

.hero-bg {
  width: 100%;
  height: 320px;
  object-fit: cover;
}

.hero-mask {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 26px;
  color: #fff;
  background: linear-gradient(180deg, rgba(4, 14, 16, 0.04) 0%, rgba(4, 14, 16, 0.78) 100%);
}

.hero-kicker {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.09em;
  text-transform: uppercase;
}

h1 {
  margin: 0;
  font-size: 34px;
  line-height: 1.25;
}

.hero-mask p {
  margin: 10px 0 0;
  line-height: 1.7;
  max-width: 760px;
}

.hero-actions {
  margin-top: 12px;
  display: flex;
  gap: 10px;
}

.ghost-link {
  display: inline-block;
  text-decoration: none;
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.76);
  border-radius: 8px;
  padding: 7px 11px;
}

.hero-stats {
  position: absolute;
  right: 16px;
  top: 16px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  width: 330px;
  gap: 8px;
}

.hero-stats article {
  background: rgba(8, 23, 22, 0.46);
  border: 1px solid rgba(255, 255, 255, 0.26);
  border-radius: 8px;
  padding: 8px 9px;
  color: #fff;
}

.hero-stats strong {
  display: block;
  font-size: 20px;
}

.hero-stats span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.88);
}

.workspace {
  display: grid;
  grid-template-columns: 430px 1fr;
  gap: 12px;
}

.filters {
  display: grid;
  grid-template-columns: 170px 130px 1fr;
  gap: 8px;
  margin-bottom: 10px;
}

.post-list {
  display: grid;
  gap: 8px;
}

.post-card {
  border: 1px solid #dbe8e3;
  border-radius: 10px;
  padding: 10px;
  background: #fff;
  cursor: pointer;
}

.post-card.active {
  border-color: #0e8c74;
  background: #f4fdf9;
}

.post-card h3 {
  margin: 0 0 6px;
  font-size: 16px;
}

.post-card p {
  margin: 0;
  color: var(--text-sub);
  line-height: 1.6;
}

.meta,
.detail-meta,
.r-meta {
  font-size: 12px;
  color: #74808e;
}

.meta {
  margin-top: 8px;
}

.ops {
  margin-top: 4px;
}

.pager {
  margin-top: 10px;
  display: flex;
  justify-content: center;
}

.detail-title {
  margin: 0;
  font-size: 24px;
}

.detail-meta {
  margin: 6px 0 10px;
}

.detail-content {
  margin: 0;
  line-height: 1.8;
  white-space: pre-wrap;
}

.reply-title {
  margin: 16px 0 8px;
}

.reply-list {
  display: grid;
  gap: 8px;
}

.reply-item {
  border: 1px solid #dbe8e3;
  border-radius: 8px;
  padding: 9px;
  background: #fff;
}

.r-content {
  margin-top: 4px;
  line-height: 1.7;
}

.reply-box {
  margin-top: 10px;
}

.reply-actions {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
}

.login-tip {
  margin-top: 12px;
  padding: 10px;
  border-radius: 8px;
  background: #ecfdf8;
  color: #0b6e5b;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.login-tip a {
  color: #0e8c74;
  text-decoration: none;
  font-weight: 600;
}

</style>
