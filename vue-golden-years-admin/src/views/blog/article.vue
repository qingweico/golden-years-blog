<template>
  <div class="app-container">
    <el-form v-show="showSearch" :model="query" size="small" inline @submit.native.prevent="search">
      <el-form-item label="文章标题">
        <el-input v-model="query.keyword" placeholder="请输入文章标题" clearable />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="query.categoryId" placeholder="请选择分类" filterable clearable>
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标签">
        <el-select v-model="query.tagId" placeholder="请选择标签" filterable clearable>
          <el-option v-for="item in tags" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="query.status" placeholder="请选择状态" clearable>
          <el-option v-for="(label, value) in statusLabels" :key="value" :label="label" :value="value" />
        </el-select>
      </el-form-item>
      <el-form-item label="删除状态">
        <el-select v-model="query.deleteStatus" placeholder="请选择状态" clearable>
          <el-option label="未删除" value="0" />
          <el-option label="已删除" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="发布时间">
        <el-date-picker
          v-model="dates"
          type="daterange"
          value-format="yyyy-MM-dd"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" native-type="submit">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <right-toolbar :show-search.sync="showSearch" @queryTable="load" />
    </el-row>
    <el-table v-loading="loading" :data="rows" row-key="id">
      <el-table-column label="封面" align="center" width="82">
        <template slot-scope="{ row }">
          <image-preview v-if="row.articleCover" :src="row.articleCover" :width="64" :height="40" />
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="文章标题" min-width="178" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <el-link
            v-if="row.articleStatus === 2 && row.isDelete === 0 && row.isAppoint === 0"
            type="primary"
            :underline="false"
            :href="articleUrl(row.id)"
            target="_blank"
            rel="noopener"
          >{{ row.title }}</el-link>
          <span v-else>{{ row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column label="作者" min-width="100" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <el-popover
            v-if="row.authorFace || row.followCounts != null || row.fansCounts != null"
            placement="right"
            trigger="click"
            width="160"
          >
            <image-preview v-if="row.authorFace" :src="row.authorFace" :width="48" :height="48" />
            <div v-if="row.followCounts != null">关注数 {{ row.followCounts }}</div>
            <div v-if="row.fansCounts != null">粉丝数 {{ row.fansCounts }}</div>
            <el-button slot="reference" type="text" size="mini">{{ row.authorName || row.authorId || '—' }}</el-button>
          </el-popover>
          <span v-else>{{ row.authorName || row.authorId || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="分类" min-width="85" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ categoryNames[row.categoryId] || '—' }}</template>
      </el-table-column>
      <el-table-column label="审核状态" align="center" width="90">
        <template slot-scope="{ row }">
          <el-tag :type="statusTypes[row.articleStatus]" size="small" effect="light">{{ publicationStatus(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="删除状态" align="center" width="90">
        <template slot-scope="{ row }">
          <el-tag :type="row.isDelete === 1 ? 'danger' : 'info'" size="small">{{ row.isDelete === 1 ? '已删除' : '未删除' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" align="center" prop="createTime" width="154">
        <template slot-scope="{ row }">{{ parseTime(row.createTime) || '—' }}</template>
      </el-table-column>
      <el-table-column label="更新时间" align="center" prop="updateTime" width="154">
        <template slot-scope="{ row }">{{ parseTime(row.updateTime) || '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" :fixed="$store.getters.device === 'desktop' ? 'right' : false" width="204" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <template v-if="row.articleStatus === 1">
            <el-button type="text" size="mini" icon="el-icon-check" @click="act(row, '审核通过', review, 1)">通过</el-button>
            <el-button type="text" size="mini" icon="el-icon-close" @click="act(row, '驳回', review, 0)">驳回</el-button>
          </template>
          <el-button
            v-if="row.articleStatus === 3"
            type="text"
            size="mini"
            icon="el-icon-refresh-left"
            @click="act(row, '重新审核', reReview)"
          >重审</el-button>
          <el-button
            type="text"
            size="mini"
            icon="el-icon-delete"
            class="text-danger"
            @click="act(row, '删除', deleteArticle)"
          >删除</el-button>
          <el-button
            v-if="row.isDelete === 1"
            type="text"
            size="mini"
            icon="el-icon-refresh-left"
            @click="act(row, '撤回删除', withdrawDelete)"
          >撤回删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="query.page" :limit.sync="query.pageSize" @pagination="load" />
  </div>
</template>

<script>
import { conditionalQueryArticle, getCategoryList, getAllTag, reviewStatus, reReview, deleteArticle, withdrawDelete } from '@/api/blog'

const emptyQuery = () => ({ keyword: '', categoryId: '', tagId: '', status: '', deleteStatus: '', page: 1, pageSize: 10 })

export default {
  name: 'Article',
  data() {
    return {
      showSearch: true,
      loading: false,
      rows: [],
      total: 0,
      categories: [],
      tags: [],
      dates: [],
      query: emptyQuery(),
      statusLabels: { 1: '审核中', 2: '审核通过', 3: '未通过', 4: '已撤回' },
      statusTypes: { 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
    }
  },
  computed: {
    categoryNames() {
      return Object.fromEntries(this.categories.map(item => [item.id, item.name]))
    }
  },
  watch: {
    '$route'(route) {
      const { categoryId, tagId } = route.query
      if (route.name === 'Article' && (categoryId || tagId)) {
        this.query = { ...emptyQuery(), categoryId: categoryId || '', tagId: tagId || '' }
        this.dates = []
        this.load()
      }
    }
  },
  created() {
    this.query.categoryId = this.$route.query.categoryId || ''
    this.query.tagId = this.$route.query.tagId || ''
    getCategoryList().then(({ data }) => { this.categories = data || [] }).catch(() => {})
    getAllTag().then(({ data }) => { this.tags = data || [] }).catch(() => {})
    this.load()
  },
  methods: {
    review: reviewStatus,
    reReview,
    deleteArticle,
    withdrawDelete,
    publicationStatus(row) {
      if (row.articleStatus === 2) {
        return row.isAppoint === 1 ? '待定时发布' : '已发布'
      }
      return this.statusLabels[row.articleStatus] || '未知'
    },
    articleUrl(id) {
      const base = process.env.VUE_APP_PORTAL_URL || (process.env.NODE_ENV === 'development' ? 'http://localhost:9527' : 'http://blog.qingweico.cn')
      return base + '/detail?id=' + encodeURIComponent(id)
    },
    search() {
      this.query.page = 1
      return this.load()
    },
    resetQuery() {
      this.query = emptyQuery()
      this.dates = []
      return this.load()
    },
    async load() {
      this.loading = true
      try {
        const [startDateStr = '', endDateStr = ''] = this.dates || []
        const { data } = await conditionalQueryArticle({ ...this.query, keyword: this.query.keyword.trim(), startDateStr, endDateStr })
        this.rows = data.rows
        this.total = data.totalNumber
      } catch {
        // Request errors are shown by the shared interceptor.
      } finally {
        this.loading = false
      }
    },
    async act(row, label, request, passOrNot) {
      try {
        await this.$modal.confirm('是否' + label + '文章「' + row.title + '」？')
        const params = passOrNot === undefined ? { articleId: row.id } : { articleId: row.id, passOrNot }
        const { msg } = await request(params)
        if (label === '删除' && this.rows.length === 1 && this.query.page > 1) this.query.page--
        this.$modal.msgSuccess(msg)
        await this.load()
      } catch {
        // Cancellation is handled locally.
      }
    }
  }
}
</script>
