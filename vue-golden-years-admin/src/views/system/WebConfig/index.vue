<template>
  <div class="app-container">
    <el-card v-loading="loading" shadow="never">
      <div slot="header">网站信息</div>
      <el-form v-if="form" :model="form" size="small" label-width="90px" @submit.native.prevent="save">
        <el-form-item label="网站 Logo">
          <div v-if="form.logo" class="mb8">
            <image-preview :src="form.logo" :width="80" :height="80" />
          </div>
          <el-button type="primary" plain size="mini" icon="el-icon-upload" @click="cropOpen = true">
            {{ form.logo ? '更换图片' : '上传图片' }}
          </el-button>
          <el-button v-if="form.logo" type="danger" plain size="mini" icon="el-icon-delete" @click="form.logo = ''">
            移除图片
          </el-button>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :xs="24" :md="12">
            <el-form-item label="网站名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入网站名称" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="网站标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入网站标题" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="网站描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入网站描述" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="网站作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入网站作者" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="备案号" prop="recordNum">
              <el-input v-model="form.recordNum" placeholder="请输入备案号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item>
          <el-button type="primary" icon="el-icon-check" native-type="submit" :loading="saving">保存</el-button>
        </el-form-item>
      </el-form>
      <el-empty v-else-if="!loading" description="网站信息加载失败">
        <el-button size="small" icon="el-icon-refresh" @click="load">重试</el-button>
      </el-empty>
    </el-card>

    <el-dialog
      class="content-dialog"
      title="裁剪网站 Logo"
      :visible.sync="cropOpen"
      width="min(560px, calc(100vw - 32px))"
      append-to-body
      :close-on-click-modal="false"
      :close-on-press-escape="!uploading"
      :show-close="!uploading"
      @closed="clearCropImage"
    >
      <div v-if="cropSource" style="height: 350px">
        <vue-cropper
          ref="cropper"
          :img="cropSource"
          auto-crop
          :auto-crop-width="300"
          :auto-crop-height="300"
          fixed-box
          output-type="png"
        />
      </div>
      <el-empty v-else description="请选择要裁剪的图片" :image-size="72" />
      <el-row :gutter="10">
        <el-col :span="24">
          <el-upload
            action="#"
            accept="image/*"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="selectCropImage"
            :disabled="uploading"
          >
            <el-button size="small" icon="el-icon-picture-outline" :disabled="uploading">选择图片</el-button>
          </el-upload>
        </el-col>
      </el-row>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" size="small" :loading="uploading" :disabled="!cropSource" @click="uploadLogo">确 定</el-button>
        <el-button size="small" :disabled="uploading" @click="cropOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { VueCropper } from 'vue-cropper'
import { uploadFace } from '@/api/user'
import { alterWebConfig, getWebConfig } from '@/api/system/webConfig'

export default {
  name: 'WebConfig',
  components: { VueCropper },
  beforeRouteLeave(to, from, next) {
    this.cropOpen = false
    next()
  },
  data() {
    return {
      form: null,
      loading: false,
      saving: false,
      cropOpen: false,
      cropSource: '',
      uploading: false
    }
  },
  created() {
    this.load()
  },
  beforeDestroy() {
    this.clearCropImage()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        const { data } = await getWebConfig()
        this.form = data
      } catch {
        // Request errors are shown by the shared interceptor.
      } finally {
        this.loading = false
      }
    },
    async save() {
      if (this.saving) return
      this.saving = true
      try {
        const { msg } = await alterWebConfig(this.form)
        this.$modal.msgSuccess(msg)
      } catch {
        // Keep the current values so they can be corrected.
      } finally {
        this.saving = false
      }
    },
    selectCropImage(file) {
      if (!file.raw || !file.raw.type.startsWith('image/')) {
        this.$modal.msgError('请选择图片文件')
        return
      }
      this.clearCropImage()
      this.cropSource = URL.createObjectURL(file.raw)
    },
    clearCropImage() {
      if (this.cropSource) URL.revokeObjectURL(this.cropSource)
      this.cropSource = ''
    },
    uploadLogo() {
      this.uploading = true
      this.$refs.cropper.getCropBlob(async blob => {
        try {
          const form = new FormData()
          form.append('file', blob, 'logo.png')
          const { data, msg } = await uploadFace(form)
          this.form.logo = data
          this.cropOpen = false
          this.$modal.msgSuccess(msg)
        } catch {
          // Keep the chosen image available for a retry.
        } finally {
          this.uploading = false
        }
      })
    }
  }
}
</script>
