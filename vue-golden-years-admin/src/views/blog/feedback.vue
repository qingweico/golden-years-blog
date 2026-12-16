<template>
  <div class="app-container feedback-admin">
    <el-form v-show="showSearch" :inline="true" size="small" @submit.native.prevent="search">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="问题、反馈编号或昵称" clearable maxlength="100" @keyup.enter.native="search" />
      </el-form-item>
      <el-form-item label="问题分类">
        <el-select v-model="query.category" placeholder="全部分类" clearable class="filter">
          <el-option v-for="(label, value) in categories" :key="value" :label="label" :value="value" />
        </el-select>
      </el-form-item>
      <el-form-item label="严重等级">
        <el-select v-model="query.severity" placeholder="全部等级" clearable class="filter">
          <el-option v-for="level in levels" :key="level.value" :label="level.name" :value="level.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="queues">
      <div class="states" role="group" aria-label="按处理状态筛选">
        <button v-for="(label, key) in queues" :key="key" type="button" :aria-pressed="query.status === key" @click="choose(key)">
          {{ label }} <span>{{ counts[key || 'ALL'] || 0 }}</span>
        </button>
      </div>
      <el-checkbox v-model="query.urgentFirst" @change="search">严重等级优先</el-checkbox>
      <right-toolbar :show-search.sync="showSearch" @queryTable="load" />
    </div>

    <el-table v-loading="loading" :data="rows" row-key="id" empty-text="没有符合条件的反馈">
      <el-table-column label="问题" min-width="235">
        <template slot-scope="{ row }">
          <button type="button" class="subject" :title="row.title" @click="open(row)">{{ row.title }}</button>
          <div class="subline">#{{ row.id }} <span v-if="row.imageCount"><i class="el-icon-picture-outline" /> {{ row.imageCount }}</span></div>
        </template>
      </el-table-column>
      <el-table-column label="问题分类" min-width="119">
        <template slot-scope="{ row }">{{ categories[row.category] }}</template>
      </el-table-column>
      <el-table-column label="严重等级" width="104">
        <template slot-scope="{ row }"><span :class="'severity level-' + row.severity">{{ levelName(row.severity) }}</span></template>
      </el-table-column>
      <el-table-column label="反馈用户" min-width="114" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.nickname || row.userId }}</template>
      </el-table-column>
      <el-table-column label="状态" width="92" align="center">
        <template slot-scope="{ row }"><el-tag size="small" :type="tones[row.status]">{{ statuses[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column label="提交时间" prop="createTime" width="158" align="center" />
      <el-table-column label="操作" width="108" align="center" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" size="mini" icon="el-icon-view" @click="open(row)">{{ canHandle ? '查看处理' : '查看详情' }}</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="query.page" :limit.sync="query.pageSize" @pagination="load" />

    <el-dialog
      title="反馈详情"
      :visible.sync="visible"
      append-to-body
      width="720px"
      top="5vh"
      custom-class="feedback-detail-dialog"
      :close-on-click-modal="false"
      :close-on-press-escape="!saving"
      :show-close="!saving"
      @closed="closed"
    >
      <div v-if="detail" class="feedback-detail">
        <div class="metadata">
          <el-tag :type="tones[detail.status]" size="small">{{ statuses[detail.status] }}</el-tag>
          <span>{{ categories[detail.category] }}</span>
          <span :class="'severity level-' + detail.severity">{{ levelName(detail.severity) }}</span>
          <span>#{{ detail.id }}</span>
        </div>
        <h3>{{ detail.title }}</h3>
        <div class="metadata">
          <span>{{ detail.nickname || '已注销用户' }}（{{ detail.userId }}）</span>
          <span>{{ detail.createTime }}</span>
          <span v-if="detail.pagePath">页面 {{ detail.pagePath }}</span>
        </div>
        <p class="description">{{ detail.description }}</p>
        <div v-if="detail.imageIds.length" v-loading="reading" class="screens">
          <el-image v-for="(url, index) in urls" :key="url" :src="url" :preview-src-list="urls" fit="cover" :alt="'问题截图 ' + (index + 1)" />
          <el-button v-if="imageError" type="text" @click="readImages(detail)">部分截图未能加载，重新加载</el-button>
        </div>
        <div v-if="detail.version" class="last-change">
          {{ detail.handler || '管理员' }} 于 {{ detail.updateTime }} 更新
        </div>
        <el-form v-if="canHandle" label-position="top" class="handling" size="small">
          <el-form-item label="处理状态">
            <el-radio-group v-model="form.status">
              <el-radio-button label="PROCESSING">处理中</el-radio-button>
              <el-radio-button label="RESOLVED">已解决</el-radio-button>
              <el-radio-button label="CLOSED">已关闭</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item :label="form.status === 'PROCESSING' ? '回复用户（选填）' : '回复用户（必填）'">
            <el-input
              v-model="form.reply"
              type="textarea"
              :rows="4"
              maxlength="1000"
              show-word-limit
              placeholder="说明处理进度、解决办法或关闭原因。此回复对提交者可见。"
            />
          </el-form-item>
        </el-form>
        <div v-else-if="detail.reply" class="description">管理员回复<br>{{ detail.reply }}</div>
      </div>
      <div slot="footer">
        <el-button :disabled="saving" @click="visible = false">关闭</el-button>
        <el-button v-if="canHandle" type="primary" :loading="saving" :disabled="!changed" @click="save">保存处理结果</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { checkPermi } from '@/utils/permission'
import { listFeedback, getFeedback, handleFeedback, fetchFeedbackImage } from '@/api/blog/feedback'

const statuses = { PENDING: '待处理', PROCESSING: '处理中', RESOLVED: '已解决', CLOSED: '已关闭' }
const initialQuery = () => ({ page: 1, pageSize: 10, category: '', severity: '', keyword: '', status: '', urgentFirst: false })

export default {
  name: 'Feedback',
  data() {
    return {
      categories: {
        STYLE: '页面样式问题', FUNCTION: '功能问题', IMPROVEMENT: '优化建议',
        PERFORMANCE: '性能与加载', CONTENT: '内容纠错', OTHER: '其他问题'
      },
      levels: [
        { value: 4, name: '非常严重' }, { value: 3, name: '严重' },
        { value: 2, name: '一般' }, { value: 1, name: '较小影响' }
      ],
      statuses,
      queues: { '': '全部', ...statuses },
      tones: { PENDING: 'warning', PROCESSING: '', RESOLVED: 'success', CLOSED: 'info' },
      query: initialQuery(), showSearch: true, rows: [], total: 0, counts: {}, loading: false, sequence: 0,
      visible: false, detail: null, form: {}, urls: [], imageError: false, reading: false, saving: false, opening: false
    }
  },
  computed: {
    canHandle() {
      return checkPermi(['blog:feedback:handle'])
    },
    changed() {
      return this.detail && (this.detail.status !== this.form.status || this.detail.reply !== this.form.reply.trim())
    }
  },
  created() {
    this.load()
  },
  beforeDestroy() {
    this.closed()
  },
  methods: {
    levelName(value) {
      return this.levels.find(level => level.value === value).name
    },
    choose(key) {
      this.query.status = key
      this.search()
    },
    reset() {
      this.query = initialQuery()
      this.load()
    },
    search() {
      this.query.page = 1
      this.load()
    },
    async load() {
      const sequence = ++this.sequence
      this.loading = true
      try {
        const { data } = await listFeedback({ ...this.query, keyword: this.query.keyword.trim() })
        if (sequence !== this.sequence) {
          return
        }
        this.rows = data.rows
        this.total = data.totalNumber
        this.counts = data.counts
        if (!this.rows.length && this.query.page > 1) {
          this.search()
        }
      } catch {
        // 请求层统一显示错误。
      } finally {
        if (sequence === this.sequence) {
          this.loading = false
        }
      }
    },
    async open(row) {
      if (this.opening) {
        return
      }
      this.opening = true
      try {
        const { data } = await getFeedback(row.id)
        this.detail = data
        this.form = { status: data.status === 'PENDING' ? 'PROCESSING' : data.status, reply: data.reply, version: data.version }
        this.visible = true
        this.readImages(data)
      } catch {
        // 请求层统一显示错误。
      } finally {
        this.opening = false
      }
    },
    async readImages(detail) {
      this.clearImages()
      this.reading = true
      const urls = await Promise.all(detail.imageIds.map(id => fetchFeedbackImage(id).catch(() => null)))
      if (this.detail !== detail) {
        urls.filter(Boolean).forEach(url => URL.revokeObjectURL(url))
        return
      }
      this.urls = urls.filter(Boolean)
      this.imageError = this.urls.length !== urls.length
      this.reading = false
    },
    clearImages() {
      this.urls.forEach(url => URL.revokeObjectURL(url))
      this.urls = []
      this.imageError = false
    },
    closed() {
      this.detail = null
      this.form = {}
      this.clearImages()
    },
    async save() {
      if (this.saving || !this.changed) {
        return
      }
      if (this.form.status !== 'PROCESSING' && !this.form.reply.trim()) {
        this.$modal.msgWarning('请填写处理结果，便于用户了解原因')
        return
      }
      this.saving = true
      try {
        await handleFeedback(this.detail.id, { ...this.form, reply: this.form.reply.trim() })
        this.$modal.msgSuccess('处理结果已保存')
        this.visible = false
        this.load()
      } catch {
        // 失败时保留回复内容。
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style scoped>
.filter { width: 140px; }
.queues, .states, .metadata, .screens { display: flex; flex-wrap: wrap; align-items: center; gap: 14px; }
.queues { justify-content: space-between; margin-bottom: 16px; }
.states { gap: 6px; margin-right: auto; }
.states button, .subject { background: transparent; color: #515c69; cursor: pointer; border: 0; }
.states button { padding: 8px 11px; border-radius: 5px; font-size: 14px; }
.states button:hover, .states button[aria-pressed="true"] { color: #176fce; background: #eaf3ff; }
.states span { margin-left: 4px; font-size: 12px; font-weight: 600; }
.subject { padding: 0; max-width: 100%; color: #2367ab; vertical-align: middle; text-overflow: ellipsis; overflow: hidden; white-space: nowrap; }
.subject:hover { text-decoration: underline; }
.subline { color: #88919e; font-size: 12px; }
.subline span { margin-left: 8px; }
.severity::before { content: ''; display: inline-block; width: 8px; height: 8px; margin-right: 6px; border-radius: 50%; background: #5da38e; }
.level-4::before { background: #dc4055; }
.level-3::before { background: #dc752c; }
.level-2::before { background: #c89728; }
.feedback-detail { max-height: 65vh; overflow-y: auto; padding: 0 6px; overflow-wrap: anywhere; }
.metadata, .last-change { font-size: 13px; color: #707b88; }
.feedback-detail h3 { margin: 14px 0 10px; font-size: 20px; color: #273345; line-height: 1.5; }
.description { white-space: pre-wrap; font-size: 15px; line-height: 1.8; margin: 20px 0; }
.screens { min-height: 82px; margin-bottom: 18px; }
.screens .el-image { width: 92px; height: 82px; border-radius: 6px; border: 1px solid #e8ebf0; }
.handling { border-top: 1px solid #e8ebf0; margin-top: 16px; padding-top: 12px; }
.handling .el-form-item:last-child { margin-bottom: 0; }
</style>
<style>
.feedback-detail-dialog { max-width: calc(100vw - 24px); }
.feedback-detail-dialog .el-dialog__body { padding: 12px 18px; }
</style>
