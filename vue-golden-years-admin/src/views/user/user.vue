<template>
  <div class="app-container">
    <el-form v-show="showSearch" :model="query" size="small" inline @submit.native.prevent="search">
      <el-form-item label="用户昵称">
        <el-input v-model="query.nickname" placeholder="请输入用户昵称" clearable />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="query.mobile" placeholder="请输入手机号" clearable />
      </el-form-item>
      <el-form-item label="账号状态">
        <el-select v-model="query.status" placeholder="请选择状态" clearable>
          <el-option label="正常" value="1" />
          <el-option label="已冻结" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="注册日期">
        <el-date-picker
          v-model="dateRange"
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
      <el-table-column label="头像" align="center" width="72">
        <template slot-scope="{ row }">
          <image-preview v-if="row.face" :src="row.face" :width="36" :height="36" />
          <el-avatar v-else :size="36" :src="defaultAvatar" />
        </template>
      </el-table-column>
      <el-table-column label="昵称" prop="nickname" min-width="130" show-overflow-tooltip />
      <el-table-column label="手机号" prop="mobile" min-width="125" show-overflow-tooltip />
      <el-table-column label="邮箱" prop="email" min-width="170" show-overflow-tooltip />
      <el-table-column label="性别" prop="sex" width="70" align="center">
        <template slot-scope="{ row }">{{ sexLabels[row.sex] || '—' }}</template>
      </el-table-column>
      <el-table-column label="账号状态" prop="available" width="105" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="String(row.available) === '1' ? 'success' : 'info'" size="small">
            {{ statusLabels[row.available] || '未知' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" prop="createTime" width="164" align="center">
        <template slot-scope="{ row }">{{ parseTime(row.createTime || row.createdTime) || '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="222" align="center" :fixed="$store.getters.device === 'desktop' ? 'right' : false" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button type="text" size="mini" icon="el-icon-view" @click="showDetails(row)">查看</el-button>
          <el-button type="text" size="mini" icon="el-icon-key" @click="resetUserPassword(row)">重置密码</el-button>
          <el-button
            v-if="statusLabels[row.available]"
            type="text"
            size="mini"
            :icon="String(row.available) === '1' ? 'el-icon-lock' : 'el-icon-unlock'"
            @click="changeStatus(row)"
          >
            {{ String(row.available) === '1' ? '冻结' : '解冻' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="query.page" :limit.sync="query.pageSize" @pagination="load" />

    <el-dialog class="content-dialog" title="查看用户" :visible.sync="open" width="min(560px, calc(100vw - 32px))" append-to-body>
      <el-descriptions v-if="detail" :column="2" border>
        <el-descriptions-item label="用户头像" :span="2">
          <image-preview v-if="detail.face" :src="detail.face" :width="64" :height="64" />
          <el-avatar v-else :size="64" :src="defaultAvatar" />
        </el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ detail.realName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ detail.nickname || '—' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detail.mobile || '—' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detail.email || '—' }}</el-descriptions-item>
        <el-descriptions-item label="生日">{{ parseTime(detail.birthday, '{y}-{m}-{d}') || '—' }}</el-descriptions-item>
        <el-descriptions-item label="省份">{{ detail.province || '—' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ sexLabels[detail.sex] || '—' }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">{{ statusLabels[detail.available] || '未知' }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { freezeOrNot, getUserList, resetPassword } from '@/api/user'
import defaultAvatar from '@/assets/images/profile.jpg'

export default {
  name: 'Users',
  beforeRouteLeave(to, from, next) {
    this.open = false
    next()
  },
  data() {
    return {
      query: { nickname: '', mobile: '', status: '', page: 1, pageSize: 10 },
      dateRange: [],
      rows: [],
      total: 0,
      showSearch: true,
      loading: false,
      open: false,
      detail: null,
      defaultAvatar,
      sexLabels: { 0: '女', 1: '男', 2: '保密' },
      statusLabels: { 0: '已冻结', 1: '正常' }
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
      Object.assign(this.query, { nickname: '', mobile: '', status: '' })
      this.dateRange = []
      return this.search()
    },
    async load() {
      this.loading = true
      try {
        const { nickname, mobile, status, page, pageSize } = this.query
        const params = new URLSearchParams({ nickname: nickname.trim(), mobile: mobile.trim(), status, page, pageSize })
        if (this.dateRange && this.dateRange.length) {
          params.set('startDate', this.dateRange[0])
          params.set('endDate', this.dateRange[1])
        }
        const { data } = await getUserList(params)
        this.rows = data.rows
        this.total = data.totalNumber
      } catch {
        // Request errors are shown by the shared interceptor.
      } finally {
        this.loading = false
      }
    },
    showDetails(row) {
      this.detail = row
      this.open = true
    },
    async changeStatus(row) {
      const freeze = String(row.available) === '1'
      const action = freeze ? '冻结' : '解冻'
      try {
        await this.$modal.confirm('是否' + action + '用户「' + (row.nickname || row.id) + '」？')
        const params = new URLSearchParams({ userId: row.id, doStatus: freeze ? '0' : '1' })
        const { msg } = await freezeOrNot(params)
        this.$modal.msgSuccess(msg)
        await this.load()
      } catch {
        // Cancellation is handled locally.
      }
    },
    async resetUserPassword(row) {
      try {
        await this.$modal.confirm('是否将用户「' + (row.nickname || row.id) + '」的密码重置为初始密码？')
        const { msg } = await resetPassword(row.id)
        this.$modal.msgSuccess(msg)
      } catch {
        // Cancellation is handled locally.
      }
    }
  }
}
</script>
