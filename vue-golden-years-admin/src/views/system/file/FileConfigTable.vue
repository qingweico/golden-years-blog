<template>
  <div>
    <el-form v-show="showSearch" :model="query" size="small" inline @submit.native.prevent="search">
      <el-form-item :label="label">
        <el-input v-model.trim="query.keyword" placeholder="请输入名称或编码" clearable />
      </el-form-item>
      <el-form-item label="上传状态">
        <el-select v-model="query.enabled" placeholder="全部" clearable style="width: 130px">
          <el-option label="已启用" :value="true" />
          <el-option label="已停用" :value="false" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" native-type="submit">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          v-hasPermi="[permission + ':add']"
          type="primary"
          plain
          size="mini"
          icon="el-icon-plus"
          :disabled="loading"
          @click="$emit('add')"
        >新增</el-button>
      </el-col>
      <right-toolbar :show-search.sync="showSearch" @queryTable="$emit('refresh')" />
    </el-row>

    <el-table v-loading="loading" :data="pageRows" row-key="code" :empty-text="'暂无' + label">
      <el-table-column :label="label + '名称'" prop="name" min-width="132" show-overflow-tooltip />
      <el-table-column :label="label + '编码'" prop="code" min-width="144" show-overflow-tooltip />
      <slot />
      <el-table-column label="上传状态" width="96" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row[statusKey] ? 'success' : 'info'" size="mini">
            {{ row[statusKey] ? '已启用' : '已停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="修改时间" width="168" align="center">
        <template slot-scope="{ row }">{{ parseTime(row.updateTime) }}</template>
      </el-table-column>
      <el-table-column
        v-if="$auth.hasPermiOr([permission + ':edit', permission + ':remove'])"
        label="操作"
        width="138"
        align="center"
        fixed="right"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="{ row }">
          <el-button
            v-hasPermi="[permission + ':edit']"
            type="text"
            size="mini"
            icon="el-icon-edit"
            @click="$emit('edit', row)"
          >修改</el-button>
          <el-button
            v-if="!row.builtIn && !row.inUse"
            v-hasPermi="[permission + ':remove']"
            type="text"
            size="mini"
            icon="el-icon-delete"
            :disabled="removing"
            @click="removeRow(row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="filtered.length > 0" :total="filtered.length" :page.sync="page" :limit.sync="limit" />
  </div>
</template>

<script>
export default {
  name: 'FileConfigTable',
  props: {
    label: { type: String, required: true },
    permission: { type: String, required: true },
    statusKey: { type: String, required: true },
    rows: { type: Array, required: true },
    loading: Boolean,
    remove: { type: Function, required: true }
  },
  data() {
    return {
      showSearch: true,
      removing: false,
      query: { keyword: '', enabled: '' },
      filter: { keyword: '', enabled: '' },
      page: 1,
      limit: 10
    }
  },
  computed: {
    filtered() {
      const { keyword, enabled } = this.filter
      return this.rows.filter(row =>
        (enabled === '' || row[this.statusKey] === enabled) &&
        (row.code.toLowerCase().includes(keyword) || row.name.toLowerCase().includes(keyword))
      )
    },
    pageRows() {
      const offset = (this.page - 1) * this.limit
      return this.filtered.slice(offset, offset + this.limit)
    }
  },
  watch: {
    filtered(rows) {
      this.page = Math.min(this.page, Math.max(1, Math.ceil(rows.length / this.limit)))
    }
  },
  methods: {
    search() {
      this.filter = { keyword: this.query.keyword.toLowerCase(), enabled: this.query.enabled }
      this.page = 1
    },
    reset() {
      this.query = { keyword: '', enabled: '' }
      this.search()
    },
    async removeRow(row) {
      if (this.removing) return
      this.removing = true
      try {
        await this.$modal.confirm('确认删除' + this.label + '「' + row.name + '」吗？')
        await this.remove(row.code)
        this.$modal.msgSuccess('删除成功')
        this.$emit('refresh')
      } catch {
        // Cancellation keeps the row. The request interceptor reports API errors.
      } finally {
        this.removing = false
      }
    }
  }
}
</script>
