<template>
  <div class="app-container">
    <el-form v-show="showSearch" :model="query" size="small" inline @submit.native.prevent="search">
      <el-form-item label="分类名称">
        <el-input v-model="query.keyword" placeholder="请输入分类名称" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" native-type="submit">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" icon="el-icon-plus" @click="edit()">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          size="mini"
          icon="el-icon-edit"
          :disabled="selected.length !== 1"
          @click="edit(selected[0])"
        >修改</el-button>
      </el-col>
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
      <el-col :span="1.5">
        <el-button type="info" plain size="mini" icon="el-icon-sort" @click="toggleSort">
          {{ query.sort ? '按创建时间排序' : '按文章数排序' }}
        </el-button>
      </el-col>
      <right-toolbar :show-search.sync="showSearch" @queryTable="load" />
    </el-row>

    <el-table v-loading="loading" :data="rows" row-key="id" @selection-change="selected = $event">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="分类名称" prop="name" min-width="140" show-overflow-tooltip />
      <el-table-column label="分类介绍" prop="description" min-width="220" show-overflow-tooltip />
      <el-table-column label="文章数" prop="articleCount" width="90" align="center">
        <template slot-scope="{ row }">{{ row.articleCount == null ? '—' : row.articleCount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center" prop="status">
        <template slot-scope="{ row }">
          <el-tag :type="Number(row.status) === 1 ? 'success' : 'info'" size="small">
            {{ Number(row.status) === 1 ? '可用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="164" align="center">
        <template slot-scope="{ row }">{{ parseTime(row.createTime) || '—' }}</template>
      </el-table-column>
      <el-table-column label="更新时间" prop="updateTime" width="164" align="center">
        <template slot-scope="{ row }">{{ parseTime(row.updateTime) || '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="132" align="center" :fixed="$store.getters.device === 'desktop' ? 'right' : false" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button type="text" size="mini" icon="el-icon-edit" @click="edit(row)">修改</el-button>
          <el-button type="text" size="mini" icon="el-icon-delete" @click="remove([row])">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="query.page" :limit.sync="query.pageSize" @pagination="load" />

    <el-dialog class="content-dialog" :title="form.id ? '修改分类' : '新增分类'" :visible.sync="open" width="min(500px, calc(100vw - 32px))" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model.trim="form.name" placeholder="请输入分类名称" maxlength="10" />
        </el-form-item>
        <el-form-item label="分类介绍" prop="description">
          <el-input
            v-model.trim="form.description"
            type="textarea"
            :rows="3"
            maxlength="100"
            show-word-limit
            placeholder="请输入分类介绍"
          />
        </el-form-item>
        <el-form-item v-if="form.id" label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">可用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" :loading="saving" @click="save">确 定</el-button>
        <el-button @click="open = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { batchDeleteCategory, deleteCategory, getCategoryListWithArticleCount, saveOrUpdateCategory } from '@/api/blog'
import { getBlogCountByBlogCategory } from '@/api/index'

export default {
  name: 'Category',
  beforeRouteLeave(to, from, next) {
    this.open = false
    next()
  },
  data() {
    return {
      query: { keyword: '', sort: false, page: 1, pageSize: 10 },
      rows: [],
      selected: [],
      total: 0,
      showSearch: true,
      loading: false,
      saving: false,
      open: false,
      form: {},
      rules: {
        name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }],
        description: [{ required: true, message: '分类介绍不能为空', trigger: 'blur' }]
      }
    }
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
      this.query.keyword = ''
      this.query.sort = false
      return this.search()
    },
    toggleSort() {
      this.query.sort = !this.query.sort
      return this.search()
    },
    async load() {
      this.loading = true
      try {
        const { keyword, sort, page, pageSize } = this.query
        const countsRequest = getBlogCountByBlogCategory()
          .then(({ data }) => new Map(data.map(item => [String(item.id), Number(item.eachCategoryArticleCount)])))
          .catch(() => null)

        // The category endpoint pages by creation time. Fetch the matching rows before sorting by count.
        const sortedCounts = sort ? await countsRequest : null
        const params = new URLSearchParams({
          keyword: keyword.trim(),
          sort,
          page: sortedCounts ? 1 : page,
          pageSize: sortedCounts ? Math.max(sortedCounts.size, pageSize) : pageSize
        })
        const [{ data }, counts] = await Promise.all([getCategoryListWithArticleCount(params), countsRequest])
        const rows = data.rows.map(row => ({ ...row, articleCount: counts && counts.get(String(row.id)) }))
        if (sortedCounts) {
          rows.sort((a, b) => (b.articleCount || 0) - (a.articleCount || 0))
        }
        const offset = (page - 1) * pageSize
        this.rows = sortedCounts ? rows.slice(offset, offset + pageSize) : rows
        this.total = data.totalNumber
      } catch {
        // Request errors are shown by the shared interceptor.
      } finally {
        this.loading = false
      }
    },
    edit(row) {
      this.form = row
        ? { id: row.id, name: row.name, oldName: row.name, description: row.description, status: Number(row.status) }
        : { id: null, name: '', description: '', status: 1 }
      this.open = true
      this.$nextTick(() => this.$refs.form.clearValidate())
    },
    save() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.saving = true
        try {
          const { msg } = await saveOrUpdateCategory(this.form)
          this.$modal.msgSuccess(msg)
          this.open = false
          await this.load()
        } catch {
          // Keep the dialog open so the fields can be corrected.
        } finally {
          this.saving = false
        }
      })
    },
    async remove(rows) {
      try {
        await this.$modal.confirm('是否删除选中的 ' + rows.length + ' 个分类？')
        const { msg } = rows.length === 1 ? await deleteCategory(rows[0].id) : await batchDeleteCategory(rows.map(row => row.id))
        if (rows.length === this.rows.length && this.query.page > 1) this.query.page--
        this.$modal.msgSuccess(msg)
        await this.load()
      } catch {
        // Cancellation is handled locally.
      }
    }
  }
}
</script>
