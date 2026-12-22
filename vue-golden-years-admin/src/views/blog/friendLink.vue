<template>
  <div class="app-container">
    <el-form v-show="showSearch" :model="query" ref="queryForm" size="small" :inline="true" label-width="68px">
      <el-form-item label="链接名称" prop="linkName">
        <el-input v-model.trim="query.linkName" placeholder="请输入链接名称" clearable @keyup.enter.native="search" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="search">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" icon="el-icon-plus" @click="edit()">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain size="mini" icon="el-icon-edit" :disabled="selected.length !== 1"
                   @click="edit(selected[0])">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain size="mini" icon="el-icon-delete"
                   :disabled="selected.length !== 1 || Boolean(deleting)" @click="remove(selected[0])">删除</el-button>
      </el-col>
      <right-toolbar :show-search.sync="showSearch" @queryTable="loadLinks" />
    </el-row>

    <el-table v-loading="loading" :data="pageLinks" row-key="id" empty-text="暂无友情链接"
              @selection-change="selected = $event">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="名称" prop="linkName" min-width="150" />
      <el-table-column label="网址" prop="linkUrl" min-width="270" show-overflow-tooltip />
      <el-table-column label="操作" width="145" align="center" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button type="text" size="mini" icon="el-icon-edit" @click="edit(row)">修改</el-button>
          <el-button type="text" size="mini" icon="el-icon-delete" :disabled="deleting === row.id" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="filteredLinks.length > 0" :total="filteredLinks.length"
                :page.sync="page" :limit.sync="pageSize" />


    <el-dialog :title="form.id ? '编辑友情链接' : '新增友情链接'" :visible.sync="visible"
               width="min(520px, calc(100% - 32px))" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px" @submit.native.prevent="save">
        <el-form-item label="名称" prop="linkName">
          <el-input v-model.trim="form.linkName" maxlength="128" />
        </el-form-item>
        <el-form-item label="网址" prop="linkUrl">
          <el-input v-model.trim="form.linkUrl" placeholder="https://example.com" maxlength="2048" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :disabled="saving" @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

const endpoint = '/fl/admin'

export default {
  name: 'FriendLink',
  data() {
    return {
      links: [],
      selected: [],
      showSearch: true,
      query: { linkName: '' },
      keyword: '',
      page: 1,
      pageSize: 10,
      loading: false,
      visible: false,
      saving: false,
      deleting: null,
      form: { id: null, linkName: '', linkUrl: '' },
      rules: {
        linkName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        linkUrl: [
          { required: true, message: '请输入网址', trigger: 'blur' },
          { type: 'url', message: '请输入有效网址', trigger: 'blur' },
          { pattern: /^https?:\/\//, message: '网址须以 http:// 或 https:// 开头', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    filteredLinks() {
      const keyword = this.keyword.toLowerCase()
      return this.links.filter(link => link.linkName.toLowerCase().includes(keyword))
    },
    pageLinks() {
      const offset = (this.page - 1) * this.pageSize
      return this.filteredLinks.slice(offset, offset + this.pageSize)
    }
  },
  created() {
    this.loadLinks()
  },
  methods: {
    search() {
      this.keyword = this.query.linkName
      this.page = 1
    },
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.search()
    },
    async loadLinks() {
      this.loading = true
      try {
        const response = await request({ url: endpoint })
        this.links = response.data
        this.page = Math.min(this.page, Math.max(1, Math.ceil(this.filteredLinks.length / this.pageSize)))
      } catch {
        // The request interceptor displays the error.
      } finally {
        this.loading = false
      }
    },
    edit(row) {
      this.form = row ? { ...row } : { id: null, linkName: '', linkUrl: '' }
      this.visible = true
      this.$nextTick(() => this.$refs.form.clearValidate())
    },
    save() {
      if (this.saving) return
      this.$refs.form.validate(async valid => {
        if (!valid || this.saving) return
        const { id, linkName, linkUrl } = this.form
        this.saving = true
        try {
          await request({
            url: id ? endpoint + '/' + encodeURIComponent(id) : endpoint,
            method: id ? 'put' : 'post',
            data: { linkName, linkUrl }
          })
          this.visible = false
          this.$modal.msgSuccess('保存成功')
          await this.loadLinks()
        } catch {
          // Keep the form open so the entry can be corrected.
        } finally {
          this.saving = false
        }
      })
    },
    async remove(row) {
      if (this.deleting) return
      try {
        await this.$modal.confirm('确定删除“' + row.linkName + '”吗？')
      } catch {
        return
      }
      if (this.deleting) return
      this.deleting = row.id
      try {
        await request({ url: endpoint + '/' + encodeURIComponent(row.id), method: 'delete' })
        this.$modal.msgSuccess('删除成功')
        await this.loadLinks()
      } catch {
        // The request interceptor displays the error.
      } finally {
        this.deleting = null
      }
    }
  }
}
</script>
