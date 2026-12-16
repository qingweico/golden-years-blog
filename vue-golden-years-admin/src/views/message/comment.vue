<template>
  <div class="app-container">
    <el-form v-show="showSearch" :model="query" size="small" inline @submit.native.prevent="search">
      <el-form-item label="评论用户">
        <el-input v-model="query.nickname" placeholder="请输入用户昵称" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" native-type="submit">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          size="mini"
          icon="el-icon-delete"
          :disabled="!selected.length"
          @click="remove(selected)"
        >删除</el-button>
      </el-col>
      <right-toolbar :show-search.sync="showSearch" @queryTable="load" />
    </el-row>
    <el-table v-loading="loading" :data="rows" row-key="id" @selection-change="selected = $event">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="评论用户" min-width="130" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.nickname || row.userId || '—' }}</template>
      </el-table-column>
      <el-table-column label="评论内容" prop="content" min-width="240" show-overflow-tooltip />
      <el-table-column label="附图" width="82" align="center">
        <template slot-scope="{ row }">
          <el-image
            v-if="row.imgSrc"
            :src="row.imgSrc"
            :preview-src-list="[row.imgSrc]"
            fit="cover"
            alt="评论附图"
            style="width: 48px; height: 48px; border-radius: 6px"
          />
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="文章 ID" prop="articleId" min-width="148" show-overflow-tooltip />
      <el-table-column label="回复对象" min-width="148" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.parentId && row.parentId !== '0' ? row.parentId : '—' }}</template>
      </el-table-column>
      <el-table-column label="评论时间" align="center" width="170">
        <template slot-scope="{ row }">{{ parseTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="90" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button type="text" size="mini" icon="el-icon-delete" @click="remove([row])">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="query.page" :limit.sync="query.pageSize" @pagination="load" />
  </div>
</template>

<script>
import { getCommentList, deleteComments } from '@/api/message/comment'

export default {
  name: 'Comment',
  data() {
    return { query: { nickname: '', page: 1, pageSize: 10 }, total: 0, rows: [], selected: [], loading: false, showSearch: true }
  },
  created() {
    this.load()
  },
  methods: {
    search() {
      this.query.page = 1
      return this.load()
    },
    resetQuery() {
      this.query.nickname = ''
      return this.search()
    },
    async load() {
      this.loading = true
      try {
        const { data } = await getCommentList({ ...this.query, nickname: this.query.nickname.trim() })
        this.rows = data.rows
        this.total = data.totalNumber
        this.selected = []
      } catch {
        // Request errors are shown by the shared interceptor.
      } finally {
        this.loading = false
      }
    },
    async remove(rows) {
      try {
        await this.$modal.confirm('是否删除选中的 ' + rows.length + ' 条评论？')
        await deleteComments(rows.map(row => row.id))
        if (rows.length === this.rows.length && this.query.page > 1) this.query.page--
        this.$modal.msgSuccess('删除成功')
        await this.load()
      } catch {
        // Cancellation is handled locally.
      }
    }
  }
}
</script>
