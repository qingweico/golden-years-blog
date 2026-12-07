<template>
  <div class="app-container">
    <el-card v-loading="loading" shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="系统配置" name="general">
          <el-form v-if="form" :model="form" size="small" label-width="125px">
            <el-form-item label="文本编辑器" prop="editorModel">
              <el-radio-group v-model="form.editorModel">
                <el-radio :label="0">富文本编辑器</el-radio>
                <el-radio :label="1">Markdown</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-check" :loading="saving" @click="save({ editorModel: form.editorModel })">
                保存
              </el-button>
            </el-form-item>
          </el-form>
          <el-empty v-else-if="!loading" description="博客设置加载失败">
            <el-button size="small" icon="el-icon-refresh" @click="load">重试</el-button>
          </el-empty>
        </el-tab-pane>

        <el-tab-pane label="本地文件存储" name="storage">
          <el-form
            v-if="form"
            ref="storageForm"
            :model="form"
            :rules="storageRules"
            size="small"
            label-width="125px"
            @submit.native.prevent="saveStorage"
          >
            <el-row>
              <el-col :xs="24" :md="16" :lg="12">
                <el-form-item label="本地文件域名" prop="localPicUrl">
                  <el-input v-model.trim="form.localPicUrl" placeholder="请输入本地文件域名" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" icon="el-icon-check" native-type="submit" :loading="saving">保存</el-button>
            </el-form-item>
          </el-form>
          <el-empty v-else-if="!loading" description="博客设置加载失败">
            <el-button size="small" icon="el-icon-refresh" @click="load">重试</el-button>
          </el-empty>
        </el-tab-pane>

        <el-tab-pane label="Redis 管理" name="redis">
          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <el-button
                type="danger"
                plain
                size="mini"
                icon="el-icon-delete"
                :loading="clearing === 'ALL'"
                :disabled="!!clearing"
                @click="clearCache(['ALL'])"
              >清空全部</el-button>
            </el-col>
          </el-row>

          <el-table :data="cacheItems" size="small">
            <el-table-column label="缓存分类" prop="group" width="130" />
            <el-table-column label="缓存项" prop="label" min-width="180" show-overflow-tooltip />
            <el-table-column label="操作" width="100" align="center" class-name="small-padding fixed-width">
              <template slot-scope="{ row }">
                <el-button
                  type="text"
                  size="mini"
                  icon="el-icon-delete"
                  :loading="clearing === row.keys[0]"
                  :disabled="!!clearing"
                  @click="clearCache(row.keys, row.label)"
                >清理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { alterSystemConfig, cleanRedisByKey, getSystemConfig } from '@/api/system/systemConfig'

const cacheItems = [
  { group: '文章', label: '博客详情', keys: ['redis_article_detail'] },
  { group: '文章', label: '博客评论', keys: ['redis_article_comment_counts'] },
  { group: '文章', label: '博客阅读量', keys: ['redis_article_read_counts'] },
  { group: '文章', label: '博客点赞量', keys: ['redis_article_star_counts', 'redis_article_already_star'] },
  { group: '文章', label: '博客收藏量', keys: ['redis_article_collect_counts', 'redis_article_already_collect'] },
  { group: '标签', label: '标签数据', keys: ['redis_article_tag'] },
  { group: '分类', label: '分类数据', keys: ['redis_article_category'] },
  { group: '分类', label: '分类文章数', keys: ['redis_article_category_with_article_count'] },
  { group: '用户', label: '用户令牌', keys: ['redis_user_token'] },
  { group: '用户', label: '用户信息', keys: ['redis_user_info'] },
  { group: '用户', label: '用户粉丝', keys: ['redis_author_fans_counts'] },
  { group: '用户', label: '用户关注', keys: ['redis_my_follow_counts'] },
  { group: '系统', label: '友情链接', keys: ['redis_friend_link'] },
  { group: '系统', label: '系统配置', keys: ['redis_system_config'] },
  { group: '系统', label: '网站配置', keys: ['redis_web_config'] }
]

export default {
  name: 'SystemConfig',
  data() {
    return {
      activeTab: 'general',
      form: null,
      loading: false,
      saving: false,
      clearing: '',
      cacheItems,
      storageRules: {
        localPicUrl: [{ pattern: /^(https?|ftp):\/\/[^\s]+$/i, message: '请输入有效的文件域名', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        const { data } = await getSystemConfig()
        this.form = data
      } catch {
        // Request errors are shown by the shared interceptor.
      } finally {
        this.loading = false
      }
    },
    saveStorage() {
      this.$refs.storageForm.validate(valid => {
        if (valid) {
          this.save({ localPicUrl: this.form.localPicUrl })
        }
      })
    },
    async save(fields) {
      if (this.saving) return
      this.saving = true
      try {
        const { msg } = await alterSystemConfig({ id: this.form.id, ...fields })
        this.$modal.msgSuccess(msg)
      } catch {
        // Keep the current values so they can be corrected.
      } finally {
        this.saving = false
      }
    },
    async clearCache(keys, label) {
      if (this.clearing) return
      const prompt = label ? '是否清理「' + label + '」缓存？' : '是否清空当前 Redis 数据库的全部数据？'
      try {
        await this.$modal.confirm(prompt)
        this.clearing = keys[0]
        const { msg } = await cleanRedisByKey(keys)
        this.$modal.msgSuccess(msg)
      } catch {
        // Cancellation is handled locally.
      } finally {
        this.clearing = ''
      }
    }
  }
}
</script>
