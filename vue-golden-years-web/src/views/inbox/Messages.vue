<template>
  <section class="inbox-content" aria-labelledby="dm-title">
    <div class="inbox-heading">
      <div class="dm-page-title">
        <h2 id="dm-title">私信</h2>
        <span v-if="viewerId" class="dm-connection" :class="{ 'dm-online': status === 'online' }" role="status">
          {{ connection }}
        </span>
      </div>
      <label v-if="viewerId && !peer" class="dm-search">
        <i class="el-icon-search" aria-hidden="true"></i>
        <input v-model="search" type="search" placeholder="搜索用户昵称" aria-label="搜索用户昵称" maxlength="32">
      </label>
    </div>

    <div v-if="!viewerId" class="inbox-empty">
      <i class="el-icon-chat-line-round" aria-hidden="true"></i>
      <h3>登录后查看私信</h3>
      <button class="inbox-primary" type="button" @click="$emit('login')">登录</button>
    </div>

    <template v-else-if="!peer">
      <div v-if="search.trim()" class="dm-thread-list" aria-label="用户搜索结果">
        <p v-if="searching" class="dm-sidebar-note" role="status">正在搜索…</p>
        <p v-else-if="searchError" class="dm-sidebar-note" role="status">{{ searchError }}</p>
        <p v-else-if="!people.length" class="dm-sidebar-note">没有找到该用户</p>
        <button v-for="person in people" :key="person.id" type="button" class="dm-thread" @click="choose(person)">
          <portal-avatar :src="person.face" :size="40" />
          <span class="dm-thread-copy"><strong>{{ person.nickname || '用户' }}</strong><small>发起私信</small></span>
          <i class="el-icon-arrow-right" aria-hidden="true"></i>
        </button>
      </div>
      <div v-else class="dm-thread-list" aria-label="已有会话">
        <p v-if="threadsLoading && !threads.length" class="dm-sidebar-note" role="status">正在加载会话…</p>
        <div v-else-if="!threads.length && !threadError" class="dm-sidebar-note dm-list-empty">
          <p>暂无会话。搜索昵称并选择联系人后即可发送私信。</p>
          <button type="button" class="inbox-primary" disabled>
            发送 <i class="dm-send-disabled" aria-hidden="true"></i>
          </button>
        </div>
        <div v-if="threadError" class="dm-sidebar-note" role="status">
          {{ threadError }} <button type="button" class="inbox-text" @click="loadThreads()">重试</button>
        </div>
        <button v-for="thread in threads" :key="thread.peer.id" type="button" class="dm-thread"
                @click="choose(thread.peer)">
          <portal-avatar :src="thread.peer.face" :size="40" />
          <span class="dm-thread-copy">
            <strong>{{ thread.peer.nickname || '用户' }}</strong>
            <small>{{ thread.latest.senderId === viewerId ? '我：' : '' }}{{ thread.latest.body }}</small>
          </span>
          <span class="dm-thread-meta">
            <time :datetime="thread.latest.createdAt">{{ time(thread.latest.createdAt, true) }}</time>
            <span v-if="thread.unread" class="dm-thread-unread">
              未读 <span class="inbox-badge">{{ thread.unread > 99 ? '99+' : thread.unread }}</span>
            </span>
            <span v-else-if="thread.latest.senderId === viewerId && typeof thread.latest.read === 'boolean'"
                  class="dm-receipt" :class="{ 'dm-receipt-unread': !thread.latest.read }">
              {{ thread.latest.read ? '已读' : '未读' }}
            </span>
          </span>
        </button>
        <button v-if="threadsMore" type="button" class="inbox-text dm-thread-more" @click="loadThreads(true)">更多会话</button>
      </div>
    </template>

    <section v-else class="dm-conversation" aria-labelledby="dm-peer">
      <div class="dm-conversation-head">
        <router-link class="inbox-icon dm-back" aria-label="返回会话列表" :to="{ name: 'portal-messages' }">
          <i class="el-icon-arrow-left" aria-hidden="true"></i>
        </router-link>
        <portal-avatar :src="person && person.face" :size="34" />
        <h3 id="dm-peer" class="dm-contact">{{ person && person.nickname || '私信会话' }}</h3>
        <router-link v-if="person" class="dm-profile-link" :to="{ path: '/homepage', query: { id: peer } }">
          查看主页 <i class="el-icon-arrow-right" aria-hidden="true"></i>
        </router-link>
      </div>
      <div ref="timeline" class="dm-timeline" role="log" aria-label="聊天消息"
           :aria-busy="historyLoading" @scroll.passive="timelineScrolled">
        <div v-if="historyMore" class="inbox-more">
          <button type="button" class="inbox-text" :disabled="historyLoading" @click="loadHistory(true)">查看更早消息</button>
        </div>
        <div v-if="historyError" class="inbox-feedback" role="status">
          {{ historyError }} <button type="button" class="inbox-text" @click="loadHistory()">重试</button>
        </div>
        <div v-if="historyLoading && !messages.length" class="inbox-empty" role="status">正在加载消息…</div>
        <div v-else-if="!historyError && !messages.length" class="inbox-empty dm-initial">
          <i class="el-icon-chat-line-square" aria-hidden="true"></i>
          <p>发条消息，打个招呼吧。</p>
        </div>
        <template v-for="(item, index) in messages">
          <p v-if="index === 0 || day(item.createdAt) !== day(messages[index - 1].createdAt)"
             :key="'day-' + item.id" class="dm-day">{{ day(item.createdAt) }}</p>
          <div :key="item.id" class="dm-message" :class="{ 'dm-own': item.senderId === viewerId }">
            <div class="dm-bubble">{{ item.body }}</div>
            <div class="dm-message-meta">
              <time :datetime="item.createdAt">{{ time(item.createdAt) }}</time>
              <span v-if="item.senderId === viewerId && typeof item.read === 'boolean'"
                    class="dm-receipt" :class="{ 'dm-receipt-unread': !item.read }">
                {{ item.read ? '已读' : '未读' }}
              </span>
            </div>
          </div>
        </template>
      </div>
      <button v-if="newBelow" type="button" class="inbox-secondary dm-jump" @click="jump()">查看新消息 <i class="el-icon-arrow-down" aria-hidden="true"></i></button>
      <form class="dm-composer" @submit.prevent="send">
        <div v-if="status === 'expired'" class="dm-send-error" role="status">
          登录已过期 <button type="button" class="inbox-text" @click="$emit('login')">重新登录</button>
        </div>
        <p v-else-if="sendError" class="dm-send-error" role="status">{{ sendError }}</p>
        <textarea v-model="draft" rows="2" maxlength="2000" aria-label="私信内容" placeholder="输入消息…"
                  @keydown.ctrl.enter.prevent="send" @keydown.meta.enter.prevent="send"></textarea>
        <div class="dm-composer-tools">
          <span>{{ draft.length }}/2000<span class="dm-keyboard"> · Ctrl / ⌘ + Enter 发送</span></span>
          <button type="submit" class="inbox-primary" :disabled="!canSend">
            {{ sending ? '发送中…' : '发送' }}
            <i :class="canSend || sending ? 'el-icon-position' : 'dm-send-disabled'" aria-hidden="true"></i>
          </button>
        </div>
      </form>
    </section>
  </section>
</template>

<script>
import { mapGetters } from 'vuex'
import PortalAvatar from '@/components/PortalAvatar'
import { getInboxHistory, getInboxPeople, getInboxPerson, getInboxThreads, readInboxMessages } from '@/api/inbox'
import { inboxState, newMessageId, refreshInboxCounts, sendInboxMessage, subscribeInbox } from '@/utils/inboxConnection'
import { inboxTime, messageDay } from '@/utils/inboxDisplay'

const compareId = (a, b) => a.length - b.length || a.localeCompare(b)

export default {
  name: 'PortalMessages',
  components: { PortalAvatar },
  data: () => ({
    threads: [], threadsMore: false, threadsLoading: false, threadError: '', threadSequence: 0,
    search: '', people: [], searching: false, searchError: '', searchSequence: 0,
    person: null, messages: [], historyMore: false, historyLoading: false, historyError: '', historySequence: 0, conversationSequence: 0,
    draft: '', sending: false, sendError: '', pendingDraft: null, readThrough: '', peerReadThrough: '',
    reading: false, newBelow: false
  }),
  computed: {
    ...mapGetters(['getUserInfo', 'getUserLoginState']),
    viewerId() { return this.getUserLoginState ? this.getUserInfo.id : '' },
    peer() { return typeof this.$route.query.peer === 'string' ? this.$route.query.peer : '' },
    status() { return inboxState.status },
    canSend() {
      return Boolean(this.viewerId && this.peer && this.draft.trim() && !this.sending && this.status === 'online')
    },
    connection() {
      return ({ online: '实时连接', expired: '登录已过期', offline: '正在重连', connecting: '正在连接' })[this.status] || '连接未建立'
    }
  },
  watch: {
    viewerId: {
      immediate: true,
      handler() {
        this.threadSequence++
        this.threads = []
        this.threadsMore = false
        this.threadsLoading = false
        this.openThread()
        this.loadThreads()
      }
    },
    peer: 'openThread',
    search(term) {
      clearTimeout(this.searchTimer)
      const request = ++this.searchSequence
      this.people = []
      this.searchError = ''
      this.searching = Boolean(term.trim())
      if (this.searching) this.searchTimer = setTimeout(() => this.searchPeople(term.trim(), request), 280)
    }
  },
  created() {
    this.unsubscribe = subscribeInbox(this.receive)
    document.addEventListener('visibilitychange', this.visible)
  },
  beforeDestroy() {
    this.threadSequence++
    this.historySequence++
    this.searchSequence++
    this.conversationSequence++
    clearTimeout(this.searchTimer)
    clearTimeout(this.threadTimer)
    if (this.unsubscribe) this.unsubscribe()
    document.removeEventListener('visibilitychange', this.visible)
  },
  methods: {
    time: inboxTime,
    day: messageDay,
    async searchPeople(term, request) {
      try {
        const { data } = await getInboxPeople(term)
        if (request === this.searchSequence) this.people = data
      } catch (error) {
        if (request === this.searchSequence) this.searchError = error.message || '搜索暂时不可用'
      } finally {
        if (request === this.searchSequence) this.searching = false
      }
    },
    choose(person) {
      this.search = ''
      this.$router.push({ name: 'portal-messages', query: { peer: person.id } })
    },
    async loadThreads(append = false) {
      if (!this.viewerId || (append && this.threadsLoading)) return
      const request = ++this.threadSequence
      const before = append && this.threads.length ? this.threads[this.threads.length - 1].latest.id : undefined
      this.threadsLoading = true
      this.threadError = ''
      try {
        const { data } = await getInboxThreads(before)
        if (request !== this.threadSequence) return
        if (append) this.threads = this.threads.concat(data.items.filter(row => !this.threads.some(t => t.peer.id === row.peer.id)))
        else this.threads = data.items
        this.threadsMore = data.more
      } catch (error) {
        if (request === this.threadSequence) this.threadError = error.message || '会话暂时无法加载'
      } finally {
        if (request === this.threadSequence) this.threadsLoading = false
      }
    },
    openThread() {
      this.historySequence++
      const current = ++this.conversationSequence
      const peer = this.peer
      this.person = this.threads.find(t => t.peer.id === peer)?.peer || null
      this.messages = []
      this.historyMore = false
      this.historyLoading = false
      this.historyError = ''
      this.draft = ''
      this.pendingDraft = null
      this.sending = false
      this.sendError = ''
      this.readThrough = ''
      this.peerReadThrough = ''
      this.reading = false
      this.newBelow = false
      if (!this.viewerId || !peer) return
      getInboxPerson(peer).then(({ data }) => {
        if (this.conversationSequence === current) this.person = data
      }).catch(() => {})
      this.loadHistory()
    },
    async loadHistory(older = false) {
      if (!this.viewerId || !this.peer || (older && this.historyLoading)) return
      const request = ++this.historySequence
      const peer = this.peer
      const before = older && this.messages.length ? this.messages[0].id : undefined
      const list = this.$refs.timeline
      const height = list ? list.scrollHeight : 0
      const top = list ? list.scrollTop : 0
      const bottom = this.nearBottom()
      const firstLoad = !this.messages.length
      this.historyLoading = true
      this.historyError = ''
      try {
        const { data } = await getInboxHistory(peer, before)
        if (request !== this.historySequence) return
        this.applyReceipt(data.readThrough)
        this.merge(data.items)
        if (older || firstLoad || data.items[0]?.id === this.messages[0]?.id) this.historyMore = data.more
        await this.$nextTick()
        if (request !== this.historySequence) return
        if (older && list) list.scrollTop = top + list.scrollHeight - height
        else if (bottom) this.jump()
      } catch (error) {
        if (request === this.historySequence) this.historyError = error.message || '聊天记录暂时无法加载'
      } finally {
        if (request === this.historySequence) this.historyLoading = false
      }
    },
    merge(items) {
      const all = new Map(this.messages.map(item => [item.id, item]))
      items.forEach(item => {
        const previous = all.get(item.id)
        const read = previous?.read === true || this.readByPeer(item) ? true : item.read
        all.set(item.id, { ...item, read })
      })
      this.messages = Array.from(all.values()).sort((a, b) => compareId(a.id, b.id))
    },
    readByPeer(item) {
      return item.senderId === this.viewerId && this.peerReadThrough &&
        compareId(item.id, this.peerReadThrough) <= 0
    },
    applyReceipt(through) {
      if (!through || (this.peerReadThrough && compareId(through, this.peerReadThrough) <= 0)) return
      this.peerReadThrough = through
      this.messages = this.messages.map(item => !item.read && this.readByPeer(item) ? { ...item, read: true } : item)
    },
    refreshThreads() {
      clearTimeout(this.threadTimer)
      this.threadTimer = setTimeout(() => this.loadThreads(), 220)
    },
    receive({ type, message, receipt }) {
      if (type === 'ready') {
        this.loadThreads()
        this.loadHistory()
      }
      if (type === 'read') this.refreshThreads()
      if (type === 'receipt' && receipt) {
        this.refreshThreads()
        if (receipt.peer === this.peer) this.applyReceipt(receipt.through)
      }
      if ((type === 'message' || type === 'ack') && message) {
        this.refreshThreads()
        const relevant = (message.senderId === this.viewerId && message.recipientId === this.peer)
          || (message.recipientId === this.viewerId && message.senderId === this.peer)
        if (relevant && !this.messages.some(item => item.id === message.id)) {
          const bottom = this.nearBottom()
          this.merge([message])
          if (bottom || message.senderId === this.viewerId) this.jump()
          else this.newBelow = true
        }
      }
    },
    nearBottom() {
      const list = this.$refs.timeline
      return !list || list.scrollHeight - list.scrollTop - list.clientHeight < 60
    },
    jump() {
      this.$nextTick(() => {
        const list = this.$refs.timeline
        if (list) list.scrollTop = list.scrollHeight
        this.timelineScrolled()
      })
    },
    timelineScrolled() {
      if (!this.nearBottom()) return
      this.newBelow = false
      this.markRead()
    },
    visible() {
      if (document.visibilityState === 'visible') this.timelineScrolled()
    },
    async markRead() {
      if (this.reading || !this.peer || document.visibilityState !== 'visible') return
      const peer = this.peer
      const current = this.conversationSequence
      const incoming = this.messages.slice().reverse().find(item => item.senderId === peer)
      if (!incoming || (this.readThrough && compareId(incoming.id, this.readThrough) <= 0)) return
      this.reading = true
      let updated = false
      try {
        await readInboxMessages(peer, incoming.id)
        refreshInboxCounts()
        if (this.conversationSequence !== current) return
        this.readThrough = incoming.id
        updated = true
        this.refreshThreads()
      } catch (error) {
        // A later scroll or reconnection retries the read.
      } finally {
        if (this.conversationSequence === current) {
          this.reading = false
          if (updated && this.nearBottom()) this.markRead()
        }
      }
    },
    async send() {
      if (!this.canSend) return
      const body = this.draft.trim()
      const peer = this.peer
      const current = this.conversationSequence
      const retry = this.pendingDraft
      const clientId = retry && retry.peer === peer && retry.body === body ? retry.clientId : newMessageId()
      this.pendingDraft = { peer, body, clientId }
      this.sending = true
      this.sendError = ''
      try {
        const message = await sendInboxMessage(peer, body, clientId)
        if (this.conversationSequence !== current) return
        this.merge([message])
        if (this.draft.trim() === body) this.draft = ''
        this.pendingDraft = null
        this.jump()
      } catch (error) {
        if (this.conversationSequence === current) this.sendError = error.message || '发送失败，请重试'
      } finally {
        if (this.conversationSequence === current) this.sending = false
      }
    }
  }
}
</script>
