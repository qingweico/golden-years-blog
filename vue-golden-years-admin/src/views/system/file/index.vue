<template>
  <div class="app-container">
    <el-form
      v-show="showSearch"
      ref="queryForm"
      :model="query"
      size="small"
      inline
      label-width="68px"
      @submit.native.prevent="search"
    >
      <el-form-item label="文件名" prop="name">
        <el-input v-model.trim="query.name" placeholder="请输入文件名" clearable />
      </el-form-item>
      <el-form-item label="存储方式" prop="storage">
        <el-select v-model="query.storage" placeholder="全部" clearable style="width: 160px">
          <el-option v-for="storage in storages" :key="storage.code" :value="storage.code" :label="storage.name" />
        </el-select>
      </el-form-item>
      <el-form-item label="用途" prop="purpose" label-width="42px">
        <el-select v-model="query.purpose" placeholder="全部" clearable :disabled="query.scope !== 'all'" style="width: 140px">
          <el-option v-for="(label, code) in purposes" :key="code" :value="code" :label="label" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" native-type="submit">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" icon="el-icon-upload2" :loading="openingUpload" @click="openUpload">上传附件</el-button>
      </el-col>
      <right-toolbar :show-search.sync="showSearch" @queryTable="load" />
    </el-row>

    <el-tabs :value="query.scope" @tab-click="switchScope">
      <el-tab-pane label="全部附件" name="all" />
      <el-tab-pane label="未引用的文章图片" name="article-image" />
      <el-tab-pane label="未引用的评论图片" name="comment-image" />
      <el-tab-pane label="未引用的反馈截图" name="feedback-image" />
    </el-tabs>

    <el-alert
      v-if="query.scope === 'article-image' || query.scope === 'comment-image'"
      class="mb8"
      title="只检查已保存的内容 图片可能仍在编辑中, 删除前请核对上传时间和用途 "
      type="warning"
      :closable="false"
      show-icon
    />
    <el-alert
      v-if="query.scope === 'feedback-image'"
      class="mb8"
      title="仅显示上传超过 24 小时、尚未被反馈引用的截图 删除时会再次检查引用 "
      type="warning"
      :closable="false"
      show-icon
    />
    <el-table v-loading="loading" :data="rows" row-key="id" empty-text="暂无附件">
      <el-table-column label="文件名" prop="originalName" min-width="200" show-overflow-tooltip />
      <el-table-column label="大小" width="100" align="right">
        <template slot-scope="{ row }">{{ formatSize(row.sizeBytes) }}</template>
      </el-table-column>
      <el-table-column label="存储方式" min-width="130" align="center" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ storageName(row.storage) }}</template>
      </el-table-column>
      <el-table-column label="用途" width="136" align="center">
        <template slot-scope="{ row }">{{ purposes[row.purpose] || row.purpose }}</template>
      </el-table-column>
      <el-table-column label="访问权限" width="90" align="center">
        <template slot-scope="{ row }">{{ row.purpose === 'feedback-image' ? '反馈详情' : (row.publicAccess ? '公开' : '后台') }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statuses[row.status].type" size="mini">{{ statuses[row.status].label }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="上传时间" width="165" align="center">
        <template slot-scope="{ row }">{{ parseTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" :width="$auth.hasPermi('system:file:remove') ? 210 : 150" align="center" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button
            type="text"
            size="mini"
            icon="el-icon-view"
            :disabled="row.purpose === 'feedback-image' || row.status !== 'ready' || removing[row.id]"
            @click="$refs.filePreview.open(row)"
          >预览</el-button>
          <el-button
            type="text"
            size="mini"
            icon="el-icon-download"
            :disabled="row.purpose === 'feedback-image' || row.status !== 'ready' || removing[row.id]"
            :loading="downloading[row.id]"
            @click="download(row)"
          >下载</el-button>
          <el-button
            v-hasPermi="['system:file:remove']"
            type="text"
            size="mini"
            icon="el-icon-delete"
            :disabled="row.status === 'pending' || downloading[row.id]"
            :loading="removing[row.id]"
            @click="confirmRemoval(row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="query.pageNum"
      :limit.sync="query.pageSize"
      @pagination="load"
    />

    <el-dialog
      title="上传附件"
      :visible.sync="visible"
      width="min(520px, calc(100% - 32px))"
      append-to-body
      :show-close="!uploading"
      :close-on-click-modal="!uploading"
      :close-on-press-escape="!uploading"
    >
      <el-form label-width="84px">
        <el-form-item label="存储方式">
          <el-select v-model="uploadStorage" :disabled="uploading">
            <el-option v-if="defaultStorage" :label="defaultStorageLabel" :value="defaultStorage" />
            <el-option v-for="storage in otherUploadStorages" :key="storage.code" :value="storage.code" :label="storage.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            ref="picker"
            action="#"
            :auto-upload="false"
            :file-list="files"
            :limit="1"
            :disabled="uploading"
            :accept="acceptedSuffixes"
            :on-change="selectFile"
            :on-remove="removeFromPicker"
            :on-exceed="fileLimit"
          >
            <el-button size="small" :disabled="uploading">选择文件</el-button>
            <div slot="tip" class="el-upload__tip">{{ uploadHint }}</div>
          </el-upload>
          <el-progress v-if="uploading" :percentage="progress" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :disabled="uploading" @click="visible = false">取消</el-button>
        <el-button type="primary" :disabled="!files.length || !uploadStorage" :loading="uploading" @click="upload">上传</el-button>
      </div>
    </el-dialog>
    <file-preview-dialog ref="filePreview" />
  </div>
</template>

<script>
import { saveAs } from 'file-saver'
import { downloadFile, listFiles, getFileUploadOptions, uploadFile, removeFile } from '@/api/system/file'
import FilePreviewDialog from './FilePreviewDialog.vue'

export default {
  name: 'File',
  components: { FilePreviewDialog },
  data() {
    return {
      query: { name: '', storage: '', purpose: '', scope: 'all', pageNum: 1, pageSize: 10 },
      showSearch: true,
      rows: [],
      total: 0,
      loading: false,
      listRequest: 0,
      uploadOptions: null,
      openingUpload: false,
      visible: false,
      uploadStorage: '',
      files: [],
      uploading: false,
      progress: 0,
      downloading: {},
      removing: {},
      purposes: {
        file: '后台附件',
        'article-image': '文章图片',
        'comment-image': '评论图片',
        'feedback-image': '反馈截图',
        avatar: '用户头像',
        'website-image': '网站图片'
      },
      statuses: {
        pending: { label: '处理中', type: 'warning' },
        ready: { label: '可下载', type: 'success' },
        failed: { label: '上传失败', type: 'danger' }
      }
    }
  },
  computed: {
    storages() {
      return this.uploadOptions ? this.uploadOptions.storages : []
    },
    uploadStorages() {
      return this.storages.filter(storage => storage.enabledUpload)
    },
    defaultStorage() {
      const code = this.uploadOptions && this.uploadOptions.defaultStorage
      return this.uploadStorages.some(storage => storage.code === code) ? code : ''
    },
    defaultStorageLabel() {
      return this.storageName(this.defaultStorage) + '（默认）'
    },
    otherUploadStorages() {
      return this.uploadStorages.filter(storage => storage.code !== this.defaultStorage)
    },
    acceptedSuffixes() {
      return this.uploadOptions ? this.uploadOptions.allowedSuffixes.map(suffix => '.' + suffix).join(',') : ''
    },
    uploadHint() {
      if (!this.uploadOptions) return ''
      const { minSizeKb, maxSizeKb, allowedSuffixes } = this.uploadOptions
      const hints = []
      if (minSizeKb !== null) hints.push('最小 ' + this.formatSize(minSizeKb * 1024))
      if (maxSizeKb !== null) hints.push('最大 ' + this.formatSize(maxSizeKb * 1024))
      if (allowedSuffixes.length) hints.push('支持 ' + allowedSuffixes.join('、'))
      hints.push('上传后仅可在后台下载')
      return hints.join(' · ')
    }
  },
  created() {
    this.load()
    this.loadUploadOptions().catch(() => {})
  },
  methods: {
    async load() {
      const current = ++this.listRequest
      this.loading = true
      try {
        const { data } = await listFiles(this.query)
        if (current !== this.listRequest) return
        const lastPage = Math.max(1, data.totalPage)
        if (this.query.pageNum > lastPage) {
          this.query.pageNum = lastPage
          return this.load()
        }
        this.rows = data.rows
        this.total = data.totalNumber
      } catch {
        if (current === this.listRequest) {
          this.rows = []
          this.total = 0
        }
      } finally {
        if (current === this.listRequest) this.loading = false
      }
    },
    switchScope(tab) {
      if (tab.name === this.query.scope) return
      this.query.scope = tab.name
      this.query.purpose = tab.name === 'all' ? '' : tab.name
      this.search()
    },
    search() {
      this.query.pageNum = 1
      this.load()
    },
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.query.scope = 'all'
      this.search()
    },
    storageName(value) {
      const storage = this.storages.find(option => option.code === value)
      return storage ? storage.name : value
    },
    formatSize(bytes) {
      if (bytes < 1024) return bytes + ' B'
      if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB'
      return (bytes / 1048576).toFixed(1) + ' MB'
    },
    async loadUploadOptions() {
      const { data } = await getFileUploadOptions()
      this.uploadOptions = data
    },
    async openUpload() {
      if (this.openingUpload) return
      this.openingUpload = true
      try {
        await this.loadUploadOptions()
        if (!this.uploadOptions.enabled || !this.uploadStorages.length) {
          this.$modal.msgWarning('当前没有可用的上传方式')
          return
        }
        this.files = []
        this.uploadStorage = this.defaultStorage || this.uploadStorages[0].code
        this.progress = 0
        this.visible = true
      } catch {
        // The global request handler displays failures.
      } finally {
        this.openingUpload = false
      }
    },
    selectFile(file, files) {
      if (!file.size) {
        this.$refs.picker.clearFiles()
        this.files = []
        this.$modal.msgError('请选择非空文件')
        return
      }
      this.files = files
    },
    removeFromPicker(file, files) {
      this.files = files
    },
    fileLimit() {
      this.$modal.msgWarning('请先移除已选文件')
    },
    async upload() {
      if (this.uploading || !this.files.length || !this.uploadStorage) return
      this.uploading = true
      this.progress = 0
      try {
        await uploadFile(this.files[0].raw, this.uploadStorage, event => {
          if (event.total) this.progress = Math.min(99, Math.round(event.loaded * 100 / event.total))
        })
        this.$modal.msgSuccess('附件上传成功')
        this.visible = false
        this.search()
      } catch {
        // Keep the selected file available for retry.
        this.load()
      } finally {
        this.uploading = false
      }
    },
    async confirmRemoval(row) {
      if (this.removing[row.id] || this.downloading[row.id] || row.status === 'pending') return
      const warning = row.publicAccess ? '原图片链接将失效 ' : ''
      const message = '将永久删除文件「' + row.originalName + '」及其记录, 无法恢复 ' + warning
      try {
        await this.$confirm(message, '删除附件', {
          type: 'warning',
          confirmButtonText: '确认删除',
          cancelButtonText: '取消',
          closeOnClickModal: false
        })
      } catch {
        return
      }
      this.$set(this.removing, row.id, true)
      try {
        await removeFile(row.id)
        this.$modal.msgSuccess('附件已删除')
        await this.load()
      } catch {
        // The global request handler displays failures.
      } finally {
        this.$delete(this.removing, row.id)
      }
    },
    async download(row) {
      if (this.downloading[row.id] || this.removing[row.id]) return
      this.$set(this.downloading, row.id, true)
      try {
        const blob = await downloadFile(row.id)
        saveAs(blob, row.originalName)
      } catch {
        // The global request handler displays failures.
      } finally {
        this.$delete(this.downloading, row.id)
      }
    }
  }
}
</script>
