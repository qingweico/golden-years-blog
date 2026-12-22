<template>
  <div class="app-container">
    <file-config-table
      ref="table"
      label="规则"
      permission="system:fileStorageRule"
      status-key="enabled"
      :rows="rows"
      :loading="loading"
      :remove="removeFileRule"
      @refresh="load"
      @add="open()"
      @edit="open"
    >
      <el-table-column label="默认存储" min-width="128" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ storageName(row.storageCode) }}</template>
      </el-table-column>
      <el-table-column label="文件大小" min-width="136" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ sizeRange(row) }}</template>
      </el-table-column>
      <el-table-column label="允许后缀" min-width="155" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.checkSuffix ? row.suffixes : '不限' }}</template>
      </el-table-column>
    </file-config-table>

    <el-dialog
      :title="editing ? '修改上传规则' : '新增上传规则'"
      :visible.sync="visible"
      append-to-body
      width="min(690px, calc(100% - 24px))"
      top="6vh"
      :close-on-click-modal="false"
      :show-close="!saving"
      :close-on-press-escape="!saving"
    >
      <el-form
        v-if="visible"
        ref="form"
        :model="form"
        :rules="rules"
        :disabled="saving"
        size="small"
        label-width="90px"
        class="file-settings"
        @submit.native.prevent
      >
        <el-form-item label="规则名称" prop="name">
          <el-input v-model.trim="form.name" placeholder="请输入规则名称" maxlength="64" />
        </el-form-item>
        <el-form-item label="规则编码" prop="code">
          <el-input v-model.trim="form.code" placeholder="与上传接口的用途一致" maxlength="32" :disabled="editing" />
        </el-form-item>
        <el-form-item label="默认存储" prop="storageCode">
          <el-select v-model="form.storageCode" placeholder="请选择默认存储" filterable>
            <el-option
              v-for="storage in storages"
              :key="storage.code"
              :value="storage.code"
              :label="storage.name + (storage.enabledUpload ? '' : '（已停用）')"
              :disabled="form.enabled && !storage.enabledUpload"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="允许上传">
          <el-switch v-model="form.enabled" />
          <span>{{ form.enabled ? '已启用' : '已停用' }}</span>
        </el-form-item>

        <div class="section wide">文件大小限制 <el-switch v-model="form.checkSize" aria-label="文件大小限制" /></div>
        <template v-if="form.checkSize">
          <el-form-item label="最小值" prop="minSizeKb">
            <el-input v-model.trim="form.minSizeKb" inputmode="numeric" placeholder="留空不限" maxlength="10">
              <template slot="append">KB</template>
            </el-input>
          </el-form-item>
          <el-form-item label="最大值" prop="maxSizeKb">
            <el-input v-model.trim="form.maxSizeKb" inputmode="numeric" placeholder="留空不限" maxlength="10">
              <template slot="append">KB</template>
            </el-input>
          </el-form-item>
          <el-form-item label="过小提示">
            <el-input v-model.trim="form.minSizeMessage" placeholder="使用默认提示" maxlength="255" />
          </el-form-item>
          <el-form-item label="过大提示">
            <el-input v-model.trim="form.maxSizeMessage" placeholder="使用默认提示" maxlength="255" />
          </el-form-item>
        </template>

        <div class="section wide">文件后缀限制 <el-switch v-model="form.checkSuffix" aria-label="文件后缀限制" /></div>
        <template v-if="form.checkSuffix">
          <el-form-item label="允许后缀" prop="suffixes" class="wide">
            <el-input v-model.trim="form.suffixes" placeholder="多个后缀用分号分隔, 如 pdf;docx;zip" maxlength="512" />
            <p v-if="imageRule" class="hint">图片入口支持 jpg、jpeg 和 png, 文件内容也会校验 </p>
          </el-form-item>
          <el-form-item label="后缀提示" class="wide">
            <el-input v-model.trim="form.suffixMessage" placeholder="使用默认提示" maxlength="255" />
          </el-form-item>
        </template>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :disabled="saving" @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import FileConfigTable from '../file/FileConfigTable'
import { listFileRules, addFileRule, updateFileRule, removeFileRule } from '@/api/system/file'

function optionalSize(value) {
  return value == null || value === '' ? null : Number(value)
}

function displaySize(kb) {
  return kb && kb % 1024 === 0 ? (kb / 1024) + ' MB' : kb + ' KB'
}

export default {
  name: 'FileStorageRule',
  components: { FileConfigTable },
  data() {
    return {
      rows: [],
      storages: [],
      loading: false,
      saving: false,
      visible: false,
      editing: false,
      form: {},
      rules: {
        name: [{ required: true, message: '请填写规则名称', trigger: 'blur' }],
        code: [
          { required: true, message: '请填写规则编码', trigger: 'blur' },
          { pattern: /^[A-Za-z0-9][A-Za-z0-9_-]*$/, message: '请用字母或数字开头, 支持 - 和 _', trigger: 'blur' }
        ],
        storageCode: [{ required: true, message: '请选择默认存储', trigger: 'change' }],
        minSizeKb: [{ pattern: /^\d+$/, message: '请填写非负整数', trigger: 'blur' }],
        maxSizeKb: [{ pattern: /^[1-9]\d*$/, message: '请填写正整数', trigger: 'blur' }],
        suffixes: [{ required: true, message: '请填写允许的后缀', trigger: 'blur' }]
      }
    }
  },
  computed: {
    imageRule() {
      return ['avatar', 'article-image', 'comment-image', 'website-image', 'feedback-image'].includes(this.form.code)
    }
  },
  created() {
    this.load()
  },
  methods: {
    removeFileRule,
    async load() {
      if (this.loading) return
      this.loading = true
      try {
        const { data } = await listFileRules()
        this.rows = data.rows
        this.storages = data.storages
      } catch {
        // The global request handler displays failures.
      } finally {
        this.loading = false
      }
    },
    storageName(code) {
      const storage = this.storages.find(item => item.code === code)
      return storage ? storage.name : code
    },
    sizeRange(row) {
      if (!row.checkSize) return '不限'
      const { minSizeKb, maxSizeKb } = row
      if (minSizeKb != null && maxSizeKb != null) return displaySize(minSizeKb) + ' – ' + displaySize(maxSizeKb)
      if (maxSizeKb != null) return '≤ ' + displaySize(maxSizeKb)
      return minSizeKb != null ? '≥ ' + displaySize(minSizeKb) : '不限'
    },
    open(row) {
      this.editing = Boolean(row)
      this.form = row ? { ...row } : {
        name: '', code: '', storageCode: '', enabled: true,
        checkSize: true, minSizeKb: '', maxSizeKb: '', minSizeMessage: '', maxSizeMessage: '',
        checkSuffix: false, suffixes: '', suffixMessage: ''
      }
      this.visible = true
    },
    async save() {
      if (this.saving) return
      const valid = await this.$refs.form.validate().catch(() => false)
      if (!valid) return
      const minSizeKb = optionalSize(this.form.minSizeKb)
      const maxSizeKb = optionalSize(this.form.maxSizeKb)
      if (this.form.checkSize) {
        if (minSizeKb == null && maxSizeKb == null) return this.$modal.msgError('请至少设置一个大小限制')
        if (minSizeKb != null && maxSizeKb != null && minSizeKb > maxSizeKb) {
          return this.$modal.msgError('最小值不能大于最大值')
        }
      }
      this.saving = true
      try {
        const submit = this.editing ? updateFileRule : addFileRule
        await submit({ ...this.form, minSizeKb, maxSizeKb })
        this.$modal.msgSuccess('上传规则已保存')
        this.visible = false
        if (!this.editing) this.$refs.table.reset()
        await this.load()
      } catch {
        // Keep the form open so invalid settings can be corrected.
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../file/config-form.scss';
</style>
