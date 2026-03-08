<template>
  <div class="forum-shell">
    <section class="panel-card left">
      <div class="head-line">
        <h2 class="page-title">论坛广场</h2>
        <div class="head-actions">
          <el-button @click="openMine">我的动态</el-button>
          <el-button type="primary" @click="publish">发布帖子</el-button>
        </div>
      </div>

      <div class="filters">
        <el-select v-model="sectionId" style="width: 180px" @change="loadPosts(1)">
          <el-option label="全部版块" :value="0" />
          <el-option v-for="s in sections" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索标题或内容" clearable @change="loadPosts(1)" />
      </div>

      <div class="post-list">
        <div class="post-card" v-for="p in posts" :key="p.id" :class="{ active: p.id === activeId }" @click="selectPost(p)">
          <div class="title">{{ p.title }}</div>
          <div class="meta">{{ p.author }} · {{ p.reply_count || 0 }} 回复 · {{ p.like_count || 0 }} 点赞</div>
          <div class="ops">
            <el-button size="small" text type="primary" @click.stop="toggleLike(p)">{{ Number(p.liked) > 0 ? '取消点赞' : '点赞' }}</el-button>
            <el-button size="small" text type="success" @click.stop="toggleFavorite(p)">{{ Number(p.favorited) > 0 ? '取消收藏' : '收藏' }}</el-button>
          </div>
        </div>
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

    <section class="panel-card right" v-if="activePost">
      <h3 class="detail-title">{{ activePost.title }}</h3>
      <p class="detail-meta">{{ activePost.author }} · {{ activePost.created_at }}</p>
      <p class="detail-content">{{ activePost.content }}</p>

      <h4 class="reply-title">回复</h4>
      <div class="reply-list">
        <div class="reply-item" v-for="r in replies" :key="r.id">
          <div class="r-meta">{{ r.author }} · {{ r.created_at }}</div>
          <div class="r-content">{{ r.content }}</div>
        </div>
      </div>

      <el-input v-model="replyText" type="textarea" :rows="3" placeholder="说点什么..." />
      <div class="reply-actions"><el-button type="primary" @click="sendReply">发送回复</el-button></div>
    </section>
  </div>

  <el-dialog v-model="createVisible" title="发布帖子" width="560px">
    <el-form :model="createForm" label-width="70px">
      <el-form-item label="版块">
        <el-select v-model="createForm.sectionId" style="width: 100%">
          <el-option v-for="s in sections" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题"><el-input v-model="createForm.title" /></el-form-item>
      <el-form-item label="内容"><el-input v-model="createForm.content" type="textarea" :rows="5" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createVisible = false">取消</el-button>
      <el-button type="primary" @click="submitPost">发布</el-button>
    </template>
  </el-dialog>

  <el-drawer v-model="mineVisible" title="我的动态" size="40%">
    <el-tabs v-model="mineTab">
      <el-tab-pane label="我的帖子" name="posts">
        <div class="mine-list">
          <div class="mine-item" v-for="i in myPosts" :key="i.id">
            <div class="mi-title">{{ i.title }}</div>
            <div class="mi-meta">{{ i.created_at }} · {{ i.reply_count }} 回复 · {{ i.like_count }} 点赞</div>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="我的回复" name="replies">
        <div class="mine-list">
          <div class="mine-item" v-for="i in myReplies" :key="i.id">
            <div class="mi-title">回复：{{ i.post_title }}</div>
            <div class="mi-content">{{ i.content }}</div>
            <div class="mi-meta">{{ i.created_at }}</div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </el-drawer>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const sections = ref([])
const posts = ref([])
const replies = ref([])
const sectionId = ref(0)
const keyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const activeId = ref(0)
const activePost = ref(null)
const replyText = ref('')

const createVisible = ref(false)
const createForm = reactive({ sectionId: 1, title: '', content: '' })

const mineVisible = ref(false)
const mineTab = ref('posts')
const myPosts = ref([])
const myReplies = ref([])

const loadSections = async () => {
  const res = await http.get('/forum/sections')
  sections.value = res.data
  if (!createForm.sectionId && sections.value.length) createForm.sectionId = sections.value[0].id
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
  posts.value = res.data.list
  total.value = res.data.total
  if (posts.value.length) {
    const keep = posts.value.find((p) => p.id === activeId.value)
    await selectPost(keep || posts.value[0])
  } else {
    activeId.value = 0
    activePost.value = null
    replies.value = []
  }
}

const selectPost = async (post) => {
  activeId.value = post.id
  const [detail, r] = await Promise.all([
    http.get(`/forum/posts/${post.id}`),
    http.get(`/forum/posts/${post.id}/replies`),
  ])
  activePost.value = detail.data
  replies.value = r.data
}

const toggleLike = async (post) => {
  const res = await http.post(`/forum/posts/${post.id}/like`)
  post.liked = res.data.liked ? 1 : 0
  post.like_count = Number(post.like_count || 0) + (res.data.liked ? 1 : -1)
}

const toggleFavorite = async (post) => {
  const res = await http.post(`/forum/posts/${post.id}/favorite`)
  post.favorited = res.data.favorited ? 1 : 0
}

const publish = () => {
  createForm.title = ''
  createForm.content = ''
  if (sections.value.length && !createForm.sectionId) createForm.sectionId = sections.value[0].id
  createVisible.value = true
}

const submitPost = async () => {
  if (!createForm.sectionId || !createForm.title || !createForm.content) {
    ElMessage.warning('请填写完整信息')
    return
  }
  await http.post('/forum/posts', createForm)
  createVisible.value = false
  ElMessage.success('发布成功')
  loadPosts(1)
}

const sendReply = async () => {
  if (!activeId.value || !replyText.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  await http.post(`/forum/posts/${activeId.value}/replies`, { content: replyText.value })
  replyText.value = ''
  const r = await http.get(`/forum/posts/${activeId.value}/replies`)
  replies.value = r.data
  const p = posts.value.find((x) => x.id === activeId.value)
  if (p) p.reply_count = Number(p.reply_count || 0) + 1
  ElMessage.success('回复成功')
}

const openMine = async () => {
  const [p, r] = await Promise.all([http.get('/forum/my/posts'), http.get('/forum/my/replies')])
  myPosts.value = p.data
  myReplies.value = r.data
  mineVisible.value = true
}

const init = async () => {
  await loadSections()
  await loadPosts(1)
}

init()
</script>

<style scoped>
.forum-shell { display: grid; grid-template-columns: 420px 1fr; gap: 14px; }
.head-line { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.head-actions { display: flex; gap: 8px; }
.filters { display: grid; grid-template-columns: 180px 1fr; gap: 8px; margin-bottom: 10px; }
.post-list { display: grid; gap: 8px; }
.post-card { border: 1px solid var(--line); border-radius: 10px; padding: 10px; background: #fff; cursor: pointer; }
.post-card.active { border-color: #0d9488; background: #f0fdfa; }
.title { font-weight: 600; margin-bottom: 4px; }
.meta { font-size: 12px; color: var(--text-sub); }
.ops { margin-top: 4px; }
.pager { margin-top: 10px; display: flex; justify-content: center; }
.detail-title { margin: 0; }
.detail-meta { color: var(--text-sub); font-size: 12px; }
.detail-content { line-height: 1.7; white-space: pre-wrap; }
.reply-title { margin: 16px 0 10px; }
.reply-list { display: grid; gap: 8px; margin-bottom: 10px; }
.reply-item { border: 1px solid #e2e8f0; border-radius: 8px; padding: 8px; }
.r-meta { color: var(--text-sub); font-size: 12px; margin-bottom: 4px; }
.reply-actions { margin-top: 10px; display: flex; justify-content: flex-end; }
.mine-list { display: grid; gap: 8px; }
.mine-item { border: 1px solid #e2e8f0; border-radius: 8px; padding: 10px; background: #fff; }
.mi-title { font-weight: 600; margin-bottom: 4px; }
.mi-content { color: #334155; line-height: 1.6; margin-bottom: 4px; }
.mi-meta { color: var(--text-sub); font-size: 12px; }
@media (max-width: 980px) { .forum-shell { grid-template-columns: 1fr; } .filters { grid-template-columns: 1fr; } }
</style>
