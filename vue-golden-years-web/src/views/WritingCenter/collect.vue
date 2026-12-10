<template>
  <section class="favorites-page" aria-labelledby="favorites-title">
    <div class="favorites-heading">
      <h1 id="favorites-title" ref="favoritesTitle" tabindex="-1">我的收藏</h1>
    </div>

    <div :aria-busy="foldersLoading">
      <p v-if="!userId || foldersLoading" class="favorites-panel favorites-status" role="status">正在加载收藏夹…</p>
      <div v-else-if="foldersError" class="favorites-panel favorites-status" role="status">
        <p>{{ foldersError }}</p>
        <button type="button" class="favorites-action" @click="loadFolders">重试</button>
      </div>
      <el-empty v-else-if="!favorites.length" class="favorites-panel" :image-size="88" description="暂无收藏夹" />
      <ul v-else class="favorites-folders">
        <li v-for="folder in favorites" :key="folder.id" class="favorites-panel favorite-folder">
          <router-link class="favorite-folder-link" :to="{ name: 'collect', query: { folder: folder.id } }"
                       @click.native="rememberFolderLink">
            <i class="el-icon-folder" aria-hidden="true"></i>
            <span class="favorite-folder-info">
              <strong>{{ folder.name || '收藏夹' }}</strong>
              <span class="favorite-folder-meta">
                <span>{{ Number(folder.open) === 1 ? '公开' : '私密' }}</span>
                <span>{{ folder.inFavorites || 0 }} 篇文章</span>
                <span v-if="folder.createTime">{{ folder.createTime }} 创建</span>
                <span v-if="folder.updateTime">{{ folder.updateTime }} 更新</span>
              </span>
            </span>
            <i class="el-icon-arrow-right" aria-hidden="true"></i>
          </router-link>
          <div class="favorite-folder-actions">
            <button type="button" class="favorites-action" @click="editFolder(folder)">
              <i class="el-icon-edit-outline" aria-hidden="true"></i> 编辑
            </button>
            <button type="button" class="favorites-action" @click="deleteFolder(folder.id)">
              <i class="el-icon-delete" aria-hidden="true"></i> 删除
            </button>
          </div>
        </li>
      </ul>
    </div>

    <el-dialog :visible="Boolean(folderId)" :title="(selectedFolder && selectedFolder.name) || '收藏夹文章'"
               width="min(700px, calc(100vw - 32px))" top="7vh" append-to-body
               @update:visible="closeArticles" @opened="focusArticles" @closed="restoreFolderFocus">
      <div ref="articlesViewport" class="favorite-articles-viewport" role="region" aria-label="收藏文章列表"
           tabindex="0" :aria-busy="articlesLoading">
        <p v-if="selectedFolder && selectedFolder.description" class="favorite-articles-description">
          {{ selectedFolder.description }}
        </p>
        <p v-if="!userId || articlesLoading" class="favorites-status" role="status">正在加载收藏文章…</p>
        <div v-else-if="articlesError" class="favorites-status" role="status">
          <p>{{ articlesError }}</p>
          <button type="button" class="favorites-action" @click="loadArticles">重试</button>
        </div>
        <el-empty v-else-if="!articles.length" :image-size="88" description="这个收藏夹暂时没有文章" />
        <ul v-else class="favorite-articles">
          <li v-for="article in articles" :key="article.id" class="favorite-article">
            <template v-if="article.available">
              <h2>
                <router-link :to="{ path: '/detail', query: { id: article.id } }" target="_blank" rel="noopener">
                  {{ article.title || '查看文章' }}
                </router-link>
              </h2>
              <p v-if="article.summary">{{ article.summary }}</p>
              <time v-if="article.createTime">{{ article.createTime }}</time>
            </template>
            <p v-else class="favorite-unavailable">文章已不可用</p>
          </li>
        </ul>
      </div>
      <div v-if="articlesTotal > pageSize && !articlesError" slot="footer" class="favorites-pagination">
        <el-pagination :current-page="articlePage" :page-size="pageSize" :total="articlesTotal"
                       :pager-count="5" layout="prev, pager, next" @current-change="changeArticlePage" />
      </div>
    </el-dialog>

    <el-dialog title="删除收藏夹" :visible.sync="deleteDialog" width="min(420px, calc(100vw - 32px))">
      <p>确定删除这个收藏夹及其收藏记录吗？</p>
      <div slot="footer">
        <el-button @click="deleteDialog = false">取消</el-button>
        <el-button type="primary" :loading="deleting" @click="confirmDelete">删除</el-button>
      </div>
    </el-dialog>

    <el-dialog title="编辑收藏夹" :visible.sync="editDialog" width="min(420px, calc(100vw - 32px))" @closed="resetForm">
      <el-form ref="form" :model="form" :rules="rules">
        <el-form-item prop="name">
          <el-input v-model="form.name" placeholder="收藏夹名称" maxlength="10" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.description" placeholder="收藏描述（可选）" type="textarea"
                    :autosize="{ minRows: 3, maxRows: 10 }" />
        </el-form-item>
        <el-form-item>
          <el-radio v-model="form.open" :label="1">公开</el-radio>
          <el-radio v-model="form.open" :label="0">私密</el-radio>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="!form.name.trim()" @click="saveFolder">确认</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script>
import { alterFavorites, deleteFavorites, getFavoriteArticles, getFavorites } from '@/api/center'
import { mapGetters } from 'vuex'

export default {
  name: 'WritingCenterFavorites',
  data() {
    return {
      favorites: [],
      foldersLoading: false,
      foldersError: '',
      foldersRequest: 0,
      articles: [],
      articlePage: 1,
      pageSize: 10,
      articlesTotal: 0,
      articlesLoading: false,
      articlesError: '',
      articlesRequest: 0,
      editDialog: false,
      deleteDialog: false,
      saving: false,
      deleting: false,
      pendingDeleteId: '',
      form: { id: '', name: '', description: '', open: 0 },
      rules: {
        name: [
          { required: true, message: '收藏夹名称不能为空', trigger: 'blur' },
          { min: 1, max: 10, message: '收藏夹名称长度在 1 到 10 个字符之间', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    ...mapGetters(['getUserInfo', 'getUserLoginState']),
    userId() { return this.getUserLoginState && this.getUserInfo ? this.getUserInfo.id : '' },
    folderId() { return typeof this.$route.query.folder === 'string' ? this.$route.query.folder : '' },
    selectedFolder() { return this.favorites.find(folder => folder.id === this.folderId) }
  },
  watch: {
    userId: {
      immediate: true,
      handler() {
        this.favorites = []
        this.loadFolders()
        this.resetArticles()
      }
    },
    folderId: 'resetArticles'
  },
  mounted() {
    if (this.folderId) this.$nextTick(this.focusArticles)
  },
  beforeDestroy() {
    this.foldersRequest++
    this.articlesRequest++
  },
  methods: {
    async loadFolders() {
      const request = ++this.foldersRequest
      this.foldersError = ''
      this.foldersLoading = Boolean(this.userId)
      if (!this.userId) return
      try {
        const { data } = await getFavorites({ userId: this.userId })
        if (request === this.foldersRequest) this.favorites = data
      } catch (error) {
        if (request === this.foldersRequest) this.foldersError = error.message || '收藏夹加载失败'
      } finally {
        if (request === this.foldersRequest) this.foldersLoading = false
      }
    },
    resetArticles() {
      this.articlePage = 1
      this.articlesTotal = 0
      this.loadArticles()
    },
    rememberFolderLink(event) {
      this.folderLink = event.currentTarget
    },
    focusArticles() {
      if (this.$refs.articlesViewport) this.$refs.articlesViewport.focus({ preventScroll: true })
    },
    closeArticles() {
      const { folder, ...query } = this.$route.query
      if (folder) this.$router.replace({ name: 'collect', query })
    },
    restoreFolderFocus() {
      const target = this.folderLink && this.folderLink.isConnected ? this.folderLink : this.$refs.favoritesTitle
      if (target) target.focus({ preventScroll: true })
      this.folderLink = null
    },
    async loadArticles() {
      const request = ++this.articlesRequest
      this.articles = []
      this.articlesError = ''
      this.articlesLoading = Boolean(this.userId && this.folderId)
      if (!this.articlesLoading) return
      try {
        const { data } = await getFavoriteArticles(this.folderId, { page: this.articlePage, pageSize: this.pageSize })
        if (request !== this.articlesRequest) return
        this.articlesTotal = data.totalNumber
        const lastPage = Math.max(1, data.totalPage)
        if (this.articlePage > lastPage) {
          this.changeArticlePage(lastPage)
          return
        }
        this.articles = data.rows
      } catch (error) {
        if (request === this.articlesRequest) this.articlesError = error.message || '收藏文章加载失败'
      } finally {
        if (request === this.articlesRequest) this.articlesLoading = false
      }
    },
    changeArticlePage(page) {
      if (page === this.articlePage) return
      this.articlePage = page
      if (this.$refs.articlesViewport) this.$refs.articlesViewport.scrollTop = 0
      this.loadArticles()
    },
    editFolder(folder) {
      this.form = { id: folder.id, name: folder.name || '', description: folder.description || '', open: Number(folder.open) }
      this.editDialog = true
    },
    resetForm() {
      this.$refs.form.clearValidate()
    },
    deleteFolder(id) {
      this.pendingDeleteId = id
      this.deleteDialog = true
    },
    async saveFolder() {
      if (this.saving) return
      this.saving = true
      try {
        await this.$refs.form.validate()
        const response = await alterFavorites({ ...this.form, name: this.form.name.trim() })
        this.$message.success(response.msg)
        this.editDialog = false
        this.loadFolders()
      } catch {
        // 表单校验和请求拦截器会显示失败原因。
      } finally {
        this.saving = false
      }
    },
    async confirmDelete() {
      if (this.deleting) return
      this.deleting = true
      try {
        const response = await deleteFavorites({ favoritesId: this.pendingDeleteId, userId: this.userId })
        this.$message.success(response.msg)
        this.deleteDialog = false
        this.loadFolders()
      } catch {
        // 请求拦截器会显示失败原因。
      } finally {
        this.deleting = false
      }
    }
  }
}
</script>

<style scoped>
.favorites-heading { margin-bottom: 18px; }
.favorites-heading h1 { margin: 0; color: var(--ink); font: 700 25px/1.3 var(--heading); overflow-wrap: anywhere; }

.favorites-panel { border: 1px solid var(--line); border-radius: var(--portal-radius); background: var(--surface); }
.favorites-folders { display: grid; gap: 10px; }
.favorite-folder { display: flex; align-items: center; gap: 8px; padding: 8px; }
.favorite-folder-link { display: flex; flex: 1; align-items: center; gap: 12px; min-width: 0; padding: 9px; border-radius: var(--portal-radius); color: var(--ink); }
.favorite-folder-link:hover, .favorites-action:hover { background: var(--paper); }
.favorite-folder-link > i { flex: none; font-size: 18px; }
.favorite-folder-link > .el-icon-arrow-right { color: var(--muted); font-size: 13px; }
.favorite-folder-info { display: grid; flex: 1; min-width: 0; gap: 5px; overflow-wrap: anywhere; }
.favorite-folder-meta { display: flex; flex-wrap: wrap; gap: 3px 12px; color: var(--muted); font-size: 12px; }
.favorite-folder-actions { display: flex; flex: none; flex-wrap: wrap; gap: 4px; }
.favorites-action { padding: 6px 9px; border: 0; border-radius: var(--portal-radius); background: transparent; color: var(--ink); font: inherit; font-size: 13px; cursor: pointer; }
.favorites-page :focus-visible, .favorite-articles-viewport :focus-visible {
  outline: 2px solid var(--ink);
  outline-offset: 2px;
}

.favorites-status { padding: 24px; color: var(--muted); text-align: center; }
.favorite-articles-viewport { max-height: 60vh; max-height: 60dvh; overflow-y: auto; overscroll-behavior: contain; }
.favorite-articles-viewport:focus-visible { outline: 2px solid var(--line); outline-offset: 2px; }
.favorite-articles-description { padding: 0 6px 12px; color: var(--muted); overflow-wrap: anywhere; }
.favorite-article { display: grid; gap: 6px; padding: 14px 6px; overflow-wrap: anywhere; }
.favorite-article + .favorite-article { border-top: 1px solid var(--line); }
.favorite-article h2 { font-size: 17px; }
.favorite-article h2 a { color: var(--ink); }
.favorite-article h2 a:hover { text-decoration: underline; }
.favorite-article p { color: var(--muted); font-size: 14px; }
.favorite-article time { color: var(--muted); font-size: 12px; }
.favorite-unavailable { font-weight: 500; }
.favorites-pagination { display: flex; justify-content: center; }
.favorites-pagination >>> .el-pager li.active,
.favorites-pagination >>> .el-pager li:hover,
.favorites-pagination >>> .el-pagination button:not(:disabled):hover { color: var(--ink); }

@media (max-width: 520px) {
  .favorite-folder { flex-wrap: wrap; }
  .favorite-folder-link { flex-basis: 100%; }
  .favorite-folder-actions { margin-left: auto; }
}
</style>
