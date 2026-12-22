<template>
  <div class="feedback-history" v-loading="loading">
    <div v-if="failed" class="fb-empty">加载失败, <button class="fb-link" type="button" @click="load(page)">重新加载</button></div>
    <div v-else-if="!loading && !rows.length" class="fb-empty">
      <i class="el-icon-chat-line-square"></i>
      <p>你还没有提交过反馈</p>
      <button class="fb-link" type="button" @click="$emit('compose')">提交第一条反馈</button>
    </div>
    <details v-for="row in rows" :key="row.id" @toggle="toggle($event, row)">
      <summary>
        <span class="fb-state" :class="row.status">{{ statuses[row.status] }}</span>
        <span class="fb-subject">{{ row.title }}<small>{{ categories[row.category] }} · {{ row.createTime }}</small></span>
        <i class="el-icon-arrow-down"></i>
      </summary>
      <div class="fb-body">
        <small>编号 {{ row.id }} · {{ levels.find(level => level.value === row.severity).name }}</small>
        <p>{{ row.description }}</p>
        <div v-if="row.urls.length" class="fb-pics">
          <el-image v-for="url in row.urls" :key="url" :src="url" :preview-src-list="row.urls" fit="cover" alt="反馈截图" />
        </div>
        <small v-if="row.imageError">部分截图未能加载, 请收起后重试</small>
        <div v-if="row.reply" class="fb-reply">
          <strong>管理员回复</strong> <small>{{ row.updateTime }}</small>
          <p>{{ row.reply }}</p>
        </div>
        <small v-else>{{ row.status === 'PENDING' ? '已收到, 等待管理员处理' : '管理员正在跟进, 请留意后续回复' }}</small>
      </div>
    </details>
    <el-pagination v-if="total > 5" small layout="prev, pager, next" :current-page="page" :page-size="5"
                   :total="total" @current-change="load" />
  </div>
</template>

<script>
import { myFeedback, feedbackImage } from '@/api/feedback'
import { categories, statuses, levels } from './options'

export default {
  name: 'FeedbackHistory',
  data() {
    return { categories, statuses, levels, rows: [], page: 1, total: 0, loading: false, failed: false }
  },
  created() {
    this.load(1)
  },
  beforeDestroy() {
    this.clear()
  },
  methods: {
    clear() {
      this.rows.forEach(row => row.urls.forEach(url => URL.revokeObjectURL(url)))
      this.rows = []
    },
    async load(page) {
      if (this.loading) {
        return
      }
      this.loading = true
      this.failed = false
      this.page = page
      this.clear()
      try {
        const { data } = await myFeedback(page)
        this.total = data.totalNumber
        this.rows = data.rows.map(row => ({ ...row, urls: [], imageError: false, fetching: false }))
      } catch {
        this.failed = true
      } finally {
        this.loading = false
      }
    },
    async toggle(event, row) {
      if (!event.target.open || !row.imageIds.length || row.fetching || (row.urls.length && !row.imageError)) {
        return
      }
      row.fetching = true
      row.imageError = false
      row.urls.forEach(url => URL.revokeObjectURL(url))
      row.urls = []
      const urls = await Promise.all(row.imageIds.map(id => feedbackImage(id).catch(() => null)))
      row.fetching = false
      if (!this.rows.includes(row)) {
        urls.filter(Boolean).forEach(url => URL.revokeObjectURL(url))
        return
      }
      row.urls = urls.filter(Boolean)
      row.imageError = urls.length !== row.urls.length
    }
  }
}
</script>

<style scoped>
.feedback-history { min-height: 210px; padding: 8px 0 20px; }
.fb-empty { text-align: center; padding: 54px 0; color: var(--muted); line-height: 2.2; }
.fb-empty i { font-size: 32px; }
details { border-bottom: 1px solid #eee; }
summary { display: flex; align-items: center; gap: 12px; padding: 15px 0; cursor: pointer; }
summary::-webkit-details-marker { display: none; }
details[open] i { transform: rotate(180deg); }
.fb-state { flex: none; font-size: 12px; background: #f4f4f4; padding: 3px 8px; border-radius: 5px; }
.PENDING { background: #fff3da; color: #885018; }
.PROCESSING { background: #eef4ff; color: #25578e; }
.RESOLVED { background: #e4f6ed; color: #236449; }
.fb-subject { flex: 1; min-width: 0; font-weight: 600; overflow-wrap: anywhere; color: var(--ink); }
small { color: #757575; font-size: 12px; font-weight: 400; }
.fb-subject small { display: block; margin-top: 4px; }
.fb-body { padding-bottom: 16px; }
.fb-body p { white-space: pre-wrap; overflow-wrap: anywhere; margin: 8px 0; line-height: 1.7; }
.fb-reply { background: #f5f6f7; border-radius: 8px; padding: 14px; margin-top: 12px; }
.fb-reply p { margin-bottom: 0; }
.el-pagination { margin-top: 18px; text-align: center; }
</style>
