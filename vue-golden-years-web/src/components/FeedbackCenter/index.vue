<template>
  <div class="feedback-entry">
    <button ref="entry" type="button" class="feedback-trigger" aria-label="用户反馈" title="用户反馈"
            aria-haspopup="dialog" @click="open">
      <i class="el-icon-chat-line-square" aria-hidden="true"></i><span>用户反馈</span>
    </button>
    <el-dialog :visible.sync="visible" append-to-body custom-class="portal-dialog feedback-dialog"
               width="640px" top="4vh" :close-on-click-modal="false" :close-on-press-escape="!sending"
               :show-close="!sending" :title="heading" @opened="focusTitle">
      <div slot="title" class="fb-heading">
        <h2>{{ heading }}</h2>
        <button v-if="!receipt" type="button" class="fb-link" :disabled="sending" @click="switchView">
          <i :class="history ? 'el-icon-edit' : 'el-icon-time'"></i>
          {{ history ? '提交反馈' : '我的反馈' }}
        </button>
      </div>
      <feedback-history v-if="visible && history" @compose="switchView" />
      <div v-else-if="receipt" class="fb-success" role="status">
        <i class="el-icon-circle-check"></i>
        <h3>反馈已收到</h3>
        <p>反馈编号 <strong>{{ receipt }}</strong></p>
        <p>你可以在「我的反馈」查看进度和管理员回复 </p>
        <el-button type="primary" @click="switchView">查看我的反馈</el-button>
        <el-button @click="visible = false">完成</el-button>
      </div>
      <form v-else-if="!history" id="feedback-form" class="fb-form" @submit.prevent="submit" @paste="paste">
        <fieldset :disabled="sending" class="fb-fields">
          <div class="fb-top">
            <label>
              <span class="fb-label">问题 <small>{{ form.title.length }}/100</small></span>
              <input ref="title" v-model="form.title" class="fb-control" maxlength="100" required
                     placeholder="用一句话概括遇到的问题或建议">
            </label>
            <label>
              <span class="fb-label">问题分类</span>
              <select v-model="form.category" class="fb-control" required>
                <option disabled value="">请选择分类</option>
                <option v-for="(label, value) in categories" :key="value" :value="value">{{ label }}</option>
              </select>
            </label>
          </div>
          <fieldset>
            <legend class="fb-label">严重等级</legend>
            <div class="fb-levels">
              <label v-for="level in levels" :key="level.value" :title="level.hint">
                <input v-model="form.severity" type="radio" name="severity" :value="level.value">
                <span><b :style="{ background: level.color }"></b>{{ level.name }}</span>
              </label>
            </div>
            <p class="fb-hint" aria-live="polite">{{ severityHint }}</p>
          </fieldset>
          <label>
            <span class="fb-label">详细描述 <small>{{ form.description.length }}/3000</small></span>
            <textarea v-model="form.description" class="fb-control" rows="6" required
                      maxlength="3000" :placeholder="descriptionHint"></textarea>
          </label>
          <div class="fb-upload" :class="{ 'is-dragging': dragging }" @dragover.prevent="dragging = true"
               @dragleave.prevent="dragging = false" @drop.prevent="drop">
            <div class="fb-label">问题截图 <small>选填 · {{ photos.length }}/5</small></div>
            <div class="fb-pics">
              <div v-for="(photo, index) in photos" :key="photo.url" class="fb-thumb">
                <el-image :src="photo.url" :preview-src-list="previews" fit="cover" :alt="'截图 ' + (index + 1)" />
                <button type="button" class="fb-remove" :aria-label="'移除截图 ' + (index + 1)" @click="removePhoto(index)">
                  <i class="el-icon-close"></i>
                </button>
              </div>
              <input ref="picker" hidden type="file" multiple accept="image/jpeg,image/png" @change="pick">
              <button v-if="photos.length < 5" class="fb-add" type="button" aria-label="添加截图" @click="$refs.picker.click()">
                <i class="el-icon-plus"></i><span>添加</span>
              </button>
              <div v-if="!photos.length" class="fb-guide">
                <span>点击、拖入或粘贴截图</span>
                <small>最多 5 张, 每张 JPG 或 PNG 不超过 4 MB</small>
              </div>
            </div>
            <p class="fb-hint"><i class="el-icon-lock"></i> 截图仅你和有权限的管理员可见, 请遮挡密码等敏感信息 </p>
          </div>
        </fieldset>
      </form>
      <div v-if="!receipt && !history" slot="footer" class="fb-actions">
        <label class="fb-path" :title="pagePath">
          <input v-model="includePage" type="checkbox" :disabled="sending"> 附带页面路径 <span>{{ pagePath }}</span>
        </label>
        <div>
          <el-button :disabled="sending" @click="visible = false">{{ hasDraft ? '稍后再填' : '取消' }}</el-button>
          <el-button type="primary" native-type="submit" form="feedback-form" :loading="sending">
            {{ sending ? progress : (loggedIn ? '提交反馈' : '登录后提交') }}
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import { submitFeedback, uploadFeedbackImages } from '@/api/feedback'
import FeedbackHistory from './History'
import { categories, levels } from './options'

function newDraft() {
  const bytes = window.crypto.getRandomValues(new Uint8Array(16))
  const requestKey = Array.from(bytes, value => value.toString(16).padStart(2, '0')).join('')
  return { requestKey, title: '', category: '', severity: 2, description: '' }
}

export default {
  name: 'FeedbackCenter',
  components: { FeedbackHistory },
  data() {
    return {
      categories, levels, visible: false, history: false, form: newDraft(), includePage: false,
      photos: [], dragging: false, sending: false, progress: '', receipt: '', resumeHistory: false
    }
  },
  computed: {
    ...mapGetters({ loggedIn: 'getUserLoginState', user: 'getUserInfo' }),
    hasDraft() {
      return !!(this.form.title || this.form.description || this.photos.length)
    },
    heading() {
      return this.history ? '我的反馈' : '用户反馈'
    },
    previews() {
      return this.photos.map(photo => photo.url)
    },
    pagePath() {
      return this.$route.path.split(/[?#]/)[0]
    },
    severityHint() {
      return this.levels.find(level => level.value === this.form.severity).hint
    },
    descriptionHint() {
      return this.form.category === 'IMPROVEMENT'
        ? '现在的操作有什么不便？你希望怎样改进？'
        : '可以按以下顺序描述, 方便我们重现问题 \n1. 在哪个页面, 做了什么操作？\n2. 实际发生了什么？\n3. 你期望看到什么结果？'
    }
  },
  watch: {
    'user.id'(id, oldId) {
      if (oldId && oldId !== id) {
        this.visible = false
        this.clear()
      }
    }
  },
  beforeDestroy() {
    this.previews.forEach(url => URL.revokeObjectURL(url))
  },
  methods: {
    open() {
      this.$emit('open')
      this.receipt = ''
      this.history = this.resumeHistory && this.loggedIn
      this.resumeHistory = false
      this.visible = true
    },
    focusTitle() {
      if (this.$refs.title) {
        this.$refs.title.focus()
      }
    },
    switchView() {
      if (!this.loggedIn) {
        this.resumeHistory = true
        this.login()
        return
      }
      this.receipt = ''
      this.history = !this.history
      this.$nextTick(this.focusTitle)
    },
    login() {
      this.visible = false
      this.$emit('login')
    },
    reauthenticate() {
      this.$message.warning('登录已过期, 请重新登录后提交')
      if (this.$listeners.login) {
        this.login()
      }
    },
    clear() {
      this.previews.forEach(url => URL.revokeObjectURL(url))
      this.photos = []
      this.includePage = false
      this.form = newDraft()
    },
    drop(event) {
      this.dragging = false
      this.addPhotos(Array.from(event.dataTransfer.files))
    },
    pick(event) {
      this.addPhotos(Array.from(event.target.files))
      event.target.value = ''
    },
    paste(event) {
      const files = Array.from(event.clipboardData.files)
      if (files.length) {
        event.preventDefault()
        this.addPhotos(files)
      }
    },
    addPhotos(files) {
      if (this.sending || !files.length) {
        return
      }
      if (files.length + this.photos.length > 5) {
        this.$message.warning('最多上传 5 张截图, 还可添加 ' + (5 - this.photos.length) + ' 张')
        return
      }
      if (files.some(file => !['image/jpeg', 'image/png'].includes(file.type) || !file.size || file.size > 4 * 1024 * 1024)) {
        this.$message.warning('请选择 4 MB 以内、非空的 JPG 或 PNG 图片')
        return
      }
      files.forEach(file => this.photos.push({ file, url: URL.createObjectURL(file), id: null }))
    },
    removePhoto(index) {
      URL.revokeObjectURL(this.photos[index].url)
      this.photos.splice(index, 1)
    },
    async submit() {
      if (this.sending) {
        return
      }
      if (!this.form.title.trim() || !this.form.category || !this.form.description.trim()) {
        this.$message.warning('请填写问题、问题分类和详细描述')
        return
      }
      if (!this.loggedIn) {
        this.login()
        return
      }
      this.sending = true
      try {
        const pending = this.photos.filter(photo => !photo.id)
        if (pending.length) {
          this.progress = '正在上传'
          const result = await uploadFeedbackImages(pending.map(photo => photo.file), event => {
            if (event.total) {
              this.progress = '上传 ' + Math.round(100 * event.loaded / event.total) + '%'
            }
          })
          if (!result.success) {
            this.reauthenticate()
            return
          }
          pending.forEach((photo, i) => { photo.id = result.data[i] })
        }
        this.progress = '正在提交'
        const result = await submitFeedback({
          ...this.form, pagePath: this.includePage ? this.pagePath : '', imageIds: this.photos.map(photo => photo.id)
        })
        if (!result.success) {
          this.reauthenticate()
          return
        }
        this.receipt = result.data.id
        this.clear()
      } catch {
        // 请求层显示错误, 保留草稿和已上传的截图供重试
      } finally {
        this.sending = false
      }
    }
  }
}
</script>

<style src="./feedback.css"></style>
