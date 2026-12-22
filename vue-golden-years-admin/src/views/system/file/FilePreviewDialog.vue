<template>
  <el-dialog
    :title="row ? '预览：' + row.originalName : '文件预览'"
    :visible.sync="visible"
    custom-class="file-preview-dialog"
    width="80%"
    top="5vh"
    append-to-body
    @close="clear"
  >
    <div v-loading="loading" class="file-preview-body">
      <img v-if="kind === 'image' && url" class="file-preview-image" :src="url" :alt="row.originalName">
      <iframe v-else-if="kind === 'pdf' && url" class="file-preview-frame" :src="url" :title="row.originalName" />
      <div v-else-if="kind === 'docx' && html" class="file-preview-document" v-html="html" />
      <pre v-else-if="kind === 'text' && !loading" class="file-preview-text">{{ text }}</pre>
      <audio v-else-if="kind === 'audio' && url" :src="url" controls preload="metadata">浏览器不支持音频预览</audio>
      <video v-else-if="kind === 'video' && url" class="file-preview-video" :src="url" controls preload="metadata">浏览器不支持视频预览</video>
      <template v-else-if="kind === 'xlsx' && sheetNames.length">
        <div class="file-preview-sheet-toolbar">
          <span>工作表</span>
          <el-select v-model="selectedSheet" size="small" @change="showSheet">
            <el-option v-for="sheet in sheetNames" :key="sheet" :label="sheet" :value="sheet" />
          </el-select>
          <span v-if="sheetRowCount > sheetRows.length">仅显示前 {{ sheetRows.length }} 行</span>
        </div>
        <div v-if="message" class="file-preview-message">{{ message }}</div>
        <div v-else class="file-preview-sheet-scroll">
          <table class="file-preview-sheet">
            <tbody>
              <tr v-for="(cells, rowIndex) in sheetRows" :key="rowIndex">
                <td v-for="(cell, columnIndex) in cells" :key="columnIndex">{{ formatCell(cell) }}</td>
              </tr>
            </tbody>
          </table>
          <div v-if="!sheetRows.length" class="file-preview-message">此工作表为空</div>
        </div>
      </template>
      <div v-else-if="!loading" class="file-preview-message">{{ message || '此格式暂不支持在线预览, 请下载后查看' }}</div>
    </div>
    <span slot="footer" class="dialog-footer">
      <el-button :loading="downloading" @click="download">下载文件</el-button>
      <el-button type="primary" @click="visible = false">关闭</el-button>
    </span>
  </el-dialog>
</template>

<script>
import { saveAs } from 'file-saver'
import { downloadFile } from '@/api/system/file'

const imageTypes = { jpg: 'image/jpeg', jpeg: 'image/jpeg', png: 'image/png', gif: 'image/gif', webp: 'image/webp', bmp: 'image/bmp' }
const audioTypes = { mp3: 'audio/mpeg', wav: 'audio/wav', ogg: 'audio/ogg', m4a: 'audio/mp4' }
const videoTypes = { mp4: 'video/mp4', webm: 'video/webm', ogv: 'video/ogg' }
const textTypes = ['txt', 'md', 'log', 'csv', 'json', 'xml', 'yml', 'yaml', 'ini', 'properties', 'js', 'css', 'html', 'htm', 'sql']
const MAX_DOCUMENT_BYTES = 20 * 1024 * 1024
const MAX_TEXT_BYTES = 2 * 1024 * 1024
const MAX_SHEET_ROWS = 200
const MAX_SHEET_COLUMNS = 30

function fileType(row) {
  const suffix = String(row.extension || (row.originalName || '').split('.').pop() || '').toLowerCase()
  if (imageTypes[suffix]) return { kind: 'image', mime: imageTypes[suffix] }
  if (suffix === 'pdf') return { kind: 'pdf', mime: 'application/pdf' }
  if (suffix === 'docx') return { kind: 'docx' }
  if (suffix === 'xlsx') return { kind: 'xlsx' }
  if (textTypes.includes(suffix)) return { kind: 'text' }
  if (audioTypes[suffix]) return { kind: 'audio', mime: audioTypes[suffix] }
  if (videoTypes[suffix]) return { kind: 'video', mime: videoTypes[suffix] }
  return { kind: 'unsupported' }
}

export default {
  name: 'FilePreviewDialog',
  data() {
    return {
      visible: false,
      row: null,
      kind: '',
      url: '',
      html: '',
      text: '',
      message: '',
      loading: false,
      downloading: false,
      sourceBlob: null,
      sheetReader: null,
      sheetNames: [],
      selectedSheet: '',
      sheetRows: [],
      sheetRowCount: 0,
      requestId: 0
    }
  },
  methods: {
    async open(row) {
      this.clear()
      this.row = row
      this.visible = true
      const current = this.requestId
      const type = fileType(row)
      this.kind = type.kind
      if (type.kind === 'unsupported') return
      const limit = type.kind === 'text' ? MAX_TEXT_BYTES : ['docx', 'xlsx'].includes(type.kind) ? MAX_DOCUMENT_BYTES : 0
      if (limit && row.sizeBytes > limit) {
        this.message = '文件较大, 请下载后查看'
        this.kind = 'unsupported'
        return
      }

      this.loading = true
      try {
        const blob = await downloadFile(row.id)
        if (current !== this.requestId || !this.visible) return
        this.sourceBlob = blob
        if (['image', 'pdf', 'audio', 'video'].includes(type.kind)) {
          this.url = URL.createObjectURL(new Blob([blob], { type: type.mime }))
        } else if (type.kind === 'text') {
          const content = await blob.text()
          if (current !== this.requestId || !this.visible) return
          this.text = content
        } else if (type.kind === 'docx') {
          const [mammothModule, purifierModule] = await Promise.all([import('mammoth'), import('dompurify')])
          const mammoth = mammothModule.default || mammothModule
          const purifier = purifierModule.default || purifierModule
          const result = await mammoth.convertToHtml({ arrayBuffer: await blob.arrayBuffer() })
          if (current !== this.requestId || !this.visible) return
          this.html = purifier.sanitize(result.value, { USE_PROFILES: { html: true }})
          if (!this.html) this.message = '文档没有可预览的内容'
        } else if (type.kind === 'xlsx') {
          const reader = await import('read-excel-file')
          if (current !== this.requestId || !this.visible) return
          this.sheetReader = reader.default
          this.sheetNames = await reader.readSheetNames(blob)
          if (current !== this.requestId || !this.visible) return
          if (this.sheetNames.length) {
            this.selectedSheet = this.sheetNames[0]
            await this.showSheet(this.selectedSheet)
          } else {
            this.message = '工作簿没有可预览的工作表'
          }
        }
      } catch (error) {
        if (current === this.requestId && this.visible) this.message = '预览失败, 请下载后查看'
      } finally {
        if (current === this.requestId) this.loading = false
      }
    },
    async showSheet(name) {
      if (!this.sheetReader || !this.sourceBlob) return
      const current = ++this.requestId
      this.loading = true
      try {
        const rows = await this.sheetReader(this.sourceBlob, { sheet: name })
        if (current !== this.requestId || !this.visible) return
        this.sheetRowCount = rows.length
        this.sheetRows = rows.slice(0, MAX_SHEET_ROWS).map(cells => cells.slice(0, MAX_SHEET_COLUMNS))
        this.message = ''
      } catch (error) {
        if (current === this.requestId && this.visible) {
          this.sheetRows = []
          this.message = '工作表预览失败, 请下载后查看'
        }
      } finally {
        if (current === this.requestId) this.loading = false
      }
    },
    formatCell(value) {
      if (value == null) return ''
      return value instanceof Date ? value.toLocaleString() : String(value)
    },
    async download() {
      if (!this.row || this.downloading) return
      const row = this.row
      this.downloading = true
      try {
        saveAs(this.sourceBlob || await downloadFile(row.id), row.originalName)
      } catch (error) {
        // The global request handler displays failures.
      } finally {
        this.downloading = false
      }
    },
    clear() {
      this.requestId++
      if (this.url) URL.revokeObjectURL(this.url)
      this.row = null
      this.kind = ''
      this.url = ''
      this.html = ''
      this.text = ''
      this.message = ''
      this.loading = false
      this.sourceBlob = null
      this.sheetReader = null
      this.sheetNames = []
      this.selectedSheet = ''
      this.sheetRows = []
      this.sheetRowCount = 0
    }
  }
}
</script>

<style>
.file-preview-dialog { max-width: 1100px; }
.file-preview-dialog .file-preview-body { min-height: 220px; max-height: 72vh; overflow: auto; text-align: center; }
.file-preview-dialog .file-preview-image { max-width: 100%; max-height: 68vh; object-fit: contain; }
.file-preview-dialog .file-preview-frame { width: 100%; height: 68vh; border: 0; }
.file-preview-dialog .file-preview-video { max-width: 100%; max-height: 68vh; }
.file-preview-dialog .file-preview-document { max-width: 800px; margin: auto; padding: 24px; text-align: left; overflow-wrap: anywhere; }
.file-preview-dialog .file-preview-document img { max-width: 100%; }
.file-preview-dialog .file-preview-text { margin: 0; padding: 20px; text-align: left; white-space: pre-wrap; overflow-wrap: anywhere; }
.file-preview-dialog .file-preview-message { padding: 80px 20px; color: #606266; }
.file-preview-dialog .file-preview-sheet-toolbar { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; text-align: left; }
.file-preview-dialog .file-preview-sheet-scroll { overflow: auto; text-align: left; }
.file-preview-dialog .file-preview-sheet { border-collapse: collapse; min-width: 100%; }
.file-preview-dialog .file-preview-sheet td { padding: 6px 10px; border: 1px solid #dcdfe6; white-space: nowrap; }
</style>
