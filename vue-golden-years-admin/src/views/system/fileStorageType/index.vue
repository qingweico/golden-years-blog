<template>
  <div class="app-container">
    <file-config-table
      ref="table"
      label="存储"
      permission="system:fileStorageType"
      status-key="enabledUpload"
      :rows="rows"
      :loading="loading"
      :remove="removeStorageType"
      @refresh="load"
      @add="open()"
      @edit="open"
    >
      <el-table-column label="存储方式" width="118" align="center">
        <template slot-scope="{ row }">{{ providers[row.provider] || row.provider }}</template>
      </el-table-column>
      <el-table-column label="本地目录 / Bucket" min-width="180" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ (row.provider === 'local' ? row.localDirectory : row.bucket) || '未配置' }}</template>
      </el-table-column>
      <el-table-column label="对象前缀" min-width="106" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.objectPrefix || '—' }}</template>
      </el-table-column>
      <el-table-column label="日期分组" width="96" align="center">
        <template slot-scope="{ row }">{{ row.groupByDate ? '按年月' : '关闭' }}</template>
      </el-table-column>
    </file-config-table>

    <el-dialog
      :title="editing ? '修改存储配置' : '新增存储配置'"
      :visible.sync="visible"
      append-to-body
      width="min(700px, calc(100% - 24px))"
      top="5vh"
      :close-on-click-modal="false"
      :show-close="!saving"
      :close-on-press-escape="!saving"
      @closed="clearCredentials"
    >
      <el-form
        v-if="visible"
        ref="form"
        :model="form"
        :rules="rules"
        :validate-on-rule-change="false"
        :disabled="saving"
        size="small"
        label-width="106px"
        class="file-settings"
        @submit.native.prevent
      >
        <el-form-item label="存储名称" prop="name">
          <el-input v-model.trim="form.name" placeholder="请输入存储名称" maxlength="64" />
        </el-form-item>
        <el-form-item label="存储编码" prop="code">
          <el-input v-model.trim="form.code" placeholder="唯一编码, 如 blog-files" maxlength="32" :disabled="editing" />
        </el-form-item>
        <el-form-item label="存储方式" prop="provider">
          <el-select v-model="form.provider" :disabled="editing" @change="changeProvider">
            <el-option v-for="(label, value) in providers" :key="value" :label="label" :value="value" />
          </el-select>
        </el-form-item>
        <el-form-item label="允许上传">
          <el-switch v-model="form.enabledUpload" />
          <span>{{ form.enabledUpload ? '已启用' : '已停用' }}</span>
        </el-form-item>

        <div class="section wide">存储位置</div>
        <el-form-item v-if="form.provider === 'local'" label="本地目录" class="wide" prop="localDirectory">
          <el-input v-model.trim="form.localDirectory" placeholder="请输入文件服务器上的绝对路径" maxlength="512" :disabled="locationLocked" />
          <p v-if="!locationLocked" class="hint">例如 D:/data/golden-years/files（Windows）或 /srv/golden-years/files（Linux） </p>
        </el-form-item>
        <template v-else-if="form.provider === 'aliyun-oss'">
          <el-form-item label="Endpoint" prop="endpoint" class="wide">
            <el-input
              v-model.trim="form.endpoint"
              placeholder="https://oss-cn-shanghai.aliyuncs.com"
              maxlength="512"
              :disabled="locationLocked"
            />
          </el-form-item>
          <el-form-item label="Bucket" prop="bucket" class="wide">
            <el-input v-model.trim="form.bucket" placeholder="请输入 Bucket 名称" maxlength="128" :disabled="locationLocked" />
          </el-form-item>
          <el-form-item label="访问密钥 ID" prop="accessKeyId" class="wide">
            <el-input v-model.trim="form.accessKeyId" :placeholder="keyPlaceholder || '请输入 AccessKey ID'" maxlength="255" autocomplete="off" />
          </el-form-item>
          <el-form-item label="访问密钥" prop="accessKeySecret" class="wide">
            <el-input
              v-model.trim="form.accessKeySecret"
              type="password"
              :placeholder="keyPlaceholder || '请输入 AccessKey Secret'"
              maxlength="255"
              autocomplete="new-password"
            />
          </el-form-item>
        </template>
        <p v-if="locationLocked" class="wide location-note">
          <i class="el-icon-lock" /> 有文件记录正在使用此位置 要更换位置, 请新增一条存储配置
        </p>

        <div class="section wide">文件路径与访问</div>
        <el-form-item label="对象前缀" prop="objectPrefix">
          <el-input v-model.trim="form.objectPrefix" placeholder="可选, 如 blog/images" maxlength="160" />
        </el-form-item>
        <el-form-item label="日期分组">
          <el-switch v-model="form.groupByDate" />
          <span>{{ form.groupByDate ? '按年月' : '关闭' }}</span>
        </el-form-item>
        <el-form-item label="图片访问地址" class="wide" prop="publicBaseUrl">
          <el-input v-model.trim="form.publicBaseUrl" placeholder="例如 https://www.example.com" maxlength="512" />
          <p class="hint">用于公开图片时, 填写浏览器可访问的网关地址 </p>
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
import FileConfigTable from '../file/FileConfigTable'
import { listStorageTypes, addStorageType, updateStorageType, removeStorageType } from '@/api/system/file'

export default {
  name: 'FileStorageType',
  components: { FileConfigTable },
  data() {
    return {
      rows: [],
      providers: { local: '本地存储', 'aliyun-oss': '阿里云 OSS' },
      loading: false,
      saving: false,
      visible: false,
      editing: false,
      locationLocked: false,
      form: {}
    }
  },
  computed: {
    keyPlaceholder() {
      return this.form.credentialsConfigured ? '已配置, 留空保留原凭据' : ''
    },
    rules() {
      const connectionRequired = this.form.enabledUpload
      const keysRequired = Boolean(this.form.accessKeyId || this.form.accessKeySecret ||
        (connectionRequired && !this.form.credentialsConfigured))
      return {
        name: [{ required: true, message: '请填写存储名称', trigger: 'blur' }],
        code: [
          { required: true, message: '请填写存储编码', trigger: 'blur' },
          { pattern: /^[A-Za-z0-9][A-Za-z0-9_-]*$/, message: '请用字母或数字开头, 支持 - 和 _', trigger: 'blur' }
        ],
        provider: [{ required: true, message: '请选择存储方式', trigger: 'change' }],
        localDirectory: [
          { required: connectionRequired, message: '请填写本地目录', trigger: 'blur' },
          { pattern: /^(?:[A-Za-z]:[\\/]|\/|\\\\[^\\/]+[\\/][^\\/]+)/, message: '本地目录必须使用绝对路径', trigger: 'blur' }
        ],
        endpoint: [{ required: connectionRequired, message: '请填写 Endpoint', trigger: 'blur' }],
        bucket: [{ required: connectionRequired, message: '请填写 Bucket', trigger: 'blur' }],
        accessKeyId: [{ required: keysRequired, message: '请填写 AccessKey ID', trigger: 'blur' }],
        accessKeySecret: [{ required: keysRequired, message: '请填写 AccessKey Secret', trigger: 'blur' }],
        objectPrefix: [{ pattern: /^[a-zA-Z0-9_-]+(\/[a-zA-Z0-9_-]+)*$/, message: '请用字母、数字、-、_ 和 /', trigger: 'blur' }],
        publicBaseUrl: [{ pattern: /^https?:\/\/[^\s?#]+$/i, message: '请填写完整的 HTTP 或 HTTPS 地址', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.load()
  },
  methods: {
    removeStorageType,
    async load() {
      if (this.loading) return
      this.loading = true
      try {
        const { data } = await listStorageTypes()
        this.rows = data
      } catch {
        // The global request handler displays failures.
      } finally {
        this.loading = false
      }
    },
    open(row) {
      this.editing = Boolean(row)
      const { inUse, locationInUse = inUse, localDirectory, endpoint, bucket } = row || {}
      this.locationLocked = Boolean(locationInUse && (localDirectory || endpoint || bucket))
      this.form = {
        name: '', code: '', provider: 'local', enabledUpload: true, groupByDate: true, localDirectory: '',
        endpoint: '', bucket: '', objectPrefix: '', publicBaseUrl: '', credentialsConfigured: false,
        ...row, accessKeyId: '', accessKeySecret: ''
      }
      this.visible = true
    },
    clearCredentials() {
      this.form.accessKeyId = ''
      this.form.accessKeySecret = ''
    },
    changeProvider() {
      this.clearCredentials()
      this.$nextTick(() => this.$refs.form.clearValidate())
    },
    async save() {
      if (this.saving) return
      const valid = await this.$refs.form.validate().catch(() => false)
      if (!valid) return
      this.saving = true
      try {
        const submit = this.editing ? updateStorageType : addStorageType
        await submit(this.form)
        this.$modal.msgSuccess('存储配置已保存')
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

.location-note {
  margin: -6px 0 16px;
  color: #788493;
  font-size: 13px;
  line-height: 20px;
}
</style>
