<template>
  <section class="inbox-content" aria-labelledby="notice-title">
    <div class="inbox-heading">
      <h2 id="notice-title">{{ category === 'likes' ? '点赞' : '评论' }}</h2>
      <button v-if="viewerId" class="inbox-text" type="button" :disabled="!counts[category] || !notices.length || updating"
              @click="markAll">
        <i class="el-icon-check" aria-hidden="true"></i> 全部已读
      </button>
    </div>

    <div v-if="!viewerId" class="inbox-empty">
      <i class="el-icon-message" aria-hidden="true"></i>
      <h3>登录后查看消息</h3>
      <button class="inbox-primary" type="button" @click="$emit('login')">登录</button>
    </div>

    <template v-else>
      <div v-if="error" class="inbox-feedback" role="status">
        <span>{{ error }}</span><button type="button" class="inbox-text" @click="load()">重试</button>
      </div>
      <div v-if="loading && !notices.length" class="inbox-empty" role="status">正在加载通知…</div>
      <div v-else-if="!error && !notices.length" class="inbox-empty">
        <i :class="category === 'likes' ? 'el-icon-thumb' : 'el-icon-chat-line-round'" aria-hidden="true"></i>
        <h3>{{ category === 'likes' ? '暂无点赞通知' : '暂无评论通知' }}</h3>
      </div>
      <ul v-else class="notice-list">
        <li v-for="item in notices" :key="item.id">
          <router-link :to="noticeTarget(item)" custom v-slot="{ href, navigate }">
            <a class="notice-item" :class="{ 'notice-unread': !item.read }" :href="href"
               @click="openNotice(item, navigate, $event)">
              <portal-avatar :src="item.actor && item.actor.face" :size="40" />
              <span class="notice-body">
                <span class="notice-line"><strong>{{ item.actor && item.actor.nickname || '用户' }}</strong> {{ description(item.kind) }}</span>
                <span v-if="item.preview" class="notice-preview">{{ item.preview }}</span>
                <span class="notice-article">
                  <i class="el-icon-document" aria-hidden="true"></i> {{ item.articleTitle || '查看文章' }}
                  <i class="el-icon-arrow-right" aria-hidden="true"></i>
                </span>
              </span>
              <span class="notice-meta">
                <time :datetime="item.createdAt">{{ time(item.createdAt) }}</time>
                <span v-if="!item.read" class="notice-dot" role="img" aria-label="未读"></span>
              </span>
            </a>
          </router-link>
        </li>
      </ul>
      <div v-if="more" class="inbox-more"><button type="button" class="inbox-secondary"
             :disabled="loading" @click="load(true)">{{ loading ? '正在加载…' : '加载更多' }}</button></div>
    </template>
  </section>
</template>

<script>
import { mapGetters } from 'vuex'
import PortalAvatar from '@/components/PortalAvatar'
import { getInboxNotices, readInboxNotices } from '@/api/inbox'
import { inboxState, refreshInboxCounts, subscribeInbox } from '@/utils/inboxConnection'
import { inboxTime } from '@/utils/inboxDisplay'

const labels = {
  ARTICLE_LIKE: '点赞了你的文章', COMMENT_LIKE: '点赞了你的评论',
  ARTICLE_COMMENT: '评论了你的文章', REPLY: '回复了你的评论'
}

export default {
  name: 'PortalNotifications',
  components: { PortalAvatar },
  data: () => ({
    notices: [], more: false, loading: false, updating: false, error: '', sequence: 0
  }),
  computed: {
    ...mapGetters(['getUserInfo', 'getUserLoginState']),
    viewerId() { return this.getUserLoginState ? this.getUserInfo.id : '' },
    category() { return this.$route.params.category === 'comments' ? 'comments' : 'likes' },
    counts() { return inboxState.counts }
  },
  watch: {
    viewerId: { immediate: true, handler: 'reset' },
    category: 'reset'
  },
  created() {
    this.unsubscribe = subscribeInbox(({ type }) => {
      if (type === 'notice' || type === 'read' || type === 'ready') this.load()
    })
  },
  beforeDestroy() {
    this.sequence++
    if (this.unsubscribe) this.unsubscribe()
  },
  methods: {
    description: kind => labels[kind] || '与你有新的互动',
    time: inboxTime,
    reset() {
      this.sequence++
      this.notices = []
      this.more = false
      this.loading = false
      this.error = ''
      this.load()
    },
    async load(append = false) {
      if (!this.viewerId || (append && this.loading)) return
      const request = ++this.sequence
      const before = append && this.notices.length ? this.notices[this.notices.length - 1].id : undefined
      this.loading = true
      this.error = ''
      try {
        const { data } = await getInboxNotices(this.category, before)
        if (request !== this.sequence) return
        this.notices = append ? this.notices.concat(data.items) : data.items
        this.more = data.more
      } catch (error) {
        if (request === this.sequence) this.error = error.message || '通知暂时无法加载'
      } finally {
        if (request === this.sequence) this.loading = false
      }
    },
    async markAll() {
      if (!this.notices.length || this.updating) return
      const category = this.category
      const newest = this.notices[0].id
      this.updating = true
      try {
        await readInboxNotices(category, newest, true)
        refreshInboxCounts()
        if (category === this.category) await this.load()
      } catch (error) {
        this.error = error.message || '无法更新已读状态'
      } finally {
        this.updating = false
      }
    },
    openNotice(item, navigate, event) {
      if (!item.read) readInboxNotices(this.category, item.id).then(refreshInboxCounts).catch(() => {})
      navigate(event)
    },
    noticeTarget(item) {
      const query = { id: item.articleId }
      if (item.commentId) query.comment = item.commentId
      return { path: '/detail', query }
    }
  }
}
</script>
