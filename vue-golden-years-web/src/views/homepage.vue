<template>
  <article v-if="profileLoaded" class="profile-page">
    <section class="profile-author profile-card" aria-labelledby="profile-name">
      <portal-avatar :src="authorInfo.face" :size="68" class="profile-avatar" />
      <h1 id="profile-name">{{ authorInfo.nickname || '用户主页' }}</h1>

      <dl v-if="authorInfo.id" class="profile-stats">
        <div>
          <dt>关注</dt>
          <dd>{{ authorInfo.myFollowCounts || 0 }}</dd>
        </div>
        <div>
          <dt>粉丝</dt>
          <dd>{{ authorInfo.myFansCounts || 0 }}</dd>
        </div>
      </dl>

      <div v-if="authorInfo.id" class="profile-actions">
        <el-button :type="isFollowUser ? 'default' : 'primary'" :icon="isFollowUser ? '' : 'el-icon-plus'"
                   :loading="updatingFollow" size="small" @click="attentionOrNot">
          {{ isFollowUser ? '已关注' : '关注' }}
        </el-button>
        <el-button class="profile-message-button" icon="el-icon-message" size="small" aria-label="私信"
                   @click="privateLetter">私信</el-button>
      </div>

      <LoginBox v-if="showLogin" @closeLoginBox="showLogin = false" />
    </section>

    <section class="profile-main" aria-labelledby="profile-articles-title">
      <h2 id="profile-articles-title">公开文章</h2>

      <div v-loading="loadingArticles" class="profile-articles">
        <ul v-if="articles.length" class="profile-posts">
          <li v-for="item in articles" :key="item.id" class="profile-post profile-card"
              :class="{ 'has-cover': item.articleCover }">
            <div class="profile-post-body">
              <h3 class="profile-post-title">
                <router-link :to="{ path: '/detail', query: { id: item.id } }" target="_blank" rel="noopener">
                  {{ item.title }}
                </router-link>
              </h3>
              <p v-if="item.summary" class="profile-post-summary">{{ item.summary }}</p>
              <ul class="profile-post-meta">
                <li v-if="item.authorVO && item.authorVO.nickname" title="作者">
                  <i class="el-icon-user" aria-hidden="true"></i>{{ item.authorVO.nickname }}
                </li>
                <li v-if="categoryNames[item.categoryId]" title="分类">
                  <i class="el-icon-folder" aria-hidden="true"></i>{{ categoryNames[item.categoryId] }}
                </li>
                <li title="阅读量" :aria-label="'阅读 ' + (item.readCounts || 0)">
                  <i class="el-icon-view" aria-hidden="true"></i>{{ item.readCounts || 0 }}
                </li>
                <li title="点赞数" :aria-label="'点赞 ' + (item.starCounts || 0)">
                  <i class="el-icon-star-off" aria-hidden="true"></i>{{ item.starCounts || 0 }}
                </li>
                <li title="评论数" :aria-label="'评论 ' + (item.commentCounts || 0)">
                  <i class="el-icon-chat-line-round" aria-hidden="true"></i>{{ item.commentCounts || 0 }}
                </li>
                <li v-if="item.createTime">
                  <i class="el-icon-time" aria-hidden="true"></i>{{ item.createTime }}
                </li>
              </ul>
            </div>

            <router-link v-if="item.articleCover" :to="{ path: '/detail', query: { id: item.id } }"
                         :aria-label="item.title" target="_blank" rel="noopener" class="profile-post-cover">
              <el-image :src="item.articleCover" fit="cover" lazy>
                <i slot="error" class="el-icon-picture-outline profile-cover-fallback" aria-hidden="true"></i>
              </el-image>
            </router-link>
          </li>
        </ul>
        <el-empty v-else-if="!loadingArticles" class="profile-card" :image-size="88" description="暂无公开文章" />

        <div v-if="total > 0" class="profile-pagination">
          <el-pagination :current-page="page" :page-size="pageSize" :pager-count="5"
                         :total="total" layout="total, prev, pager, next, jumper"
                         @current-change="handleCurrentChange" />
        </div>
      </div>
    </section>

    <Rank :author-id="authorId" class="profile-ranking" />
  </article>
</template>

<script>
import PortalAvatar from "@/components/PortalAvatar";
import { attention, cancelAttention, getAuthorArticleList, getAuthorInfo, hasFollowThisAuthorOrNot } from '@/api/homepage';
import { getBlogCategory } from '@/api';
import { mapGetters } from 'vuex';
import LoginBox from '@/components/LoginBox';
import Rank from '@/components/HotBlog';

export default {
  name: 'homepage',
  components: { PortalAvatar, LoginBox, Rank },
  data() {
    return {
      authorInfo: {},
      profileLoaded: false,
      articles: [],
      categoryNames: Object.create(null),
      isFollowUser: false,
      updatingFollow: false,
      loadingArticles: false,
      page: 1,
      pageSize: 5,
      total: 0,
      showLogin: false
    };
  },
  computed: {
    ...mapGetters(['getUserInfo', 'getUserLoginState']),
    authorId() {
      const id = this.$route.query.id;
      return typeof id === 'string' ? id : '';
    },
    viewerId() {
      return this.getUserLoginState && this.getUserInfo ? this.getUserInfo.id : '';
    },
    isOwnProfile() {
      return Boolean(this.viewerId) && String(this.viewerId) === String(this.authorInfo.id);
    }
  },
  watch: {
    authorId: {
      immediate: true,
      handler(authorId) {
        this.authorInfo = {};
        this.profileLoaded = false;
        this.articles = [];
        this.total = 0;
        this.page = 1;
        this.showLogin = false;
        this.loadingArticles = false;
        if (authorId) {
          this.queryUserInfo();
        } else {
          this.$router.replace('/404');
        }
      }
    },
    viewerId() {
      if (this.profileLoaded) {
        this.getFollowStatus();
      }
    }
  },
  created() {
    getBlogCategory().then(({ data }) => {
      if (Array.isArray(data)) {
        const names = Object.create(null);
        data.forEach(item => { names[item.id] = item.name; });
        this.categoryNames = names;
      }
    }).catch(() => {});
  },
  methods: {
    async getAuthorArticleList() {
      const { authorId, page } = this;
      const params = new URLSearchParams({ authorId, page, pageSize: this.pageSize });
      this.loadingArticles = true;
      try {
        const response = await getAuthorArticleList(params);
        if (authorId === this.authorId && page === this.page) {
          const content = response.data || {};
          this.articles = Array.isArray(content.rows) ? content.rows : [];
          const total = content.totalNumber == null ? content.records : content.totalNumber;
          this.total = Number(total) || 0;
        }
      } catch (error) {
        // The request interceptor reports the error.
      } finally {
        if (authorId === this.authorId && page === this.page) {
          this.loadingArticles = false;
        }
      }
    },
    queryUserInfo() {
      const authorId = this.authorId;
      return getAuthorInfo(new URLSearchParams({ userId: authorId })).then(({ data }) => {
        if (authorId === this.authorId) {
          if (!data || !data.id) {
            this.$router.replace('/404');
            return;
          }
          this.authorInfo = data;
          this.profileLoaded = true;
          this.getFollowStatus();
          this.getAuthorArticleList();
        }
      }).catch(() => {
        if (authorId === this.authorId) {
          this.$router.replace('/500');
        }
      });
    },
    getFollowStatus() {
      this.isFollowUser = false;
      const { authorId, viewerId } = this;
      if (!authorId || !viewerId) return;
      hasFollowThisAuthorOrNot(new URLSearchParams({ userId: authorId, fanId: viewerId })).then(({ data }) => {
        if (authorId === this.authorId && viewerId === this.viewerId) {
          this.isFollowUser = data === true;
        }
      }).catch(() => {});
    },
    async attentionOrNot() {
      const { authorId, viewerId } = this;
      if (!viewerId) {
        this.showLogin = true;
        return;
      }

      const follow = !this.isFollowUser;
      const changeFollow = follow ? attention : cancelAttention;
      this.updatingFollow = true;
      try {
        const response = await changeFollow({ authorId, fanId: viewerId });
        if (authorId === this.authorId && viewerId === this.viewerId) {
          this.isFollowUser = follow;
          this.queryUserInfo();
          this.$message.success(response.msg);
        }
      } catch (error) {
        // The request interceptor reports the error.
      } finally {
        this.updatingFollow = false;
      }
    },
    privateLetter() {
      if (!this.viewerId) {
        this.showLogin = true;
        return;
      }
      if (this.authorId) {
        const query = this.isOwnProfile ? {} : { peer: this.authorId };
        this.$router.push({ name: 'portal-messages', query });
      }
    },
    handleCurrentChange(page) {
      this.page = page;
      this.getAuthorArticleList();
    }
  }
};
</script>

<style scoped>
.profile-page {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(260px, 320px);
  grid-template-rows: auto 1fr;
  grid-template-areas: "articles author" "articles ranking";
  gap: 24px;
  align-items: start;
  overflow: visible;
}

.profile-card {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--portal-radius);
  box-shadow: 0 3px 12px rgb(0 0 0 / 4%);
}

.profile-author {
  grid-area: author;
  display: grid;
  gap: 16px;
  justify-items: center;
  min-width: 0;
  padding: clamp(18px, 3vw, 26px);
  text-align: center;
}

.profile-avatar {
  background-color: var(--paper);
  color: var(--muted);
  font-size: 30px;
}

.profile-author h1 {
  margin: 0;
  color: var(--ink);
  font: 700 23px/1.3 var(--heading);
  overflow-wrap: anywhere;
}

.profile-stats,
.profile-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  width: 100%;
}

.profile-stats {
  margin: 0;
  padding-block: 14px;
  border-block: 1px solid var(--line);
}

.profile-stats > div {
  display: flex;
  flex-direction: column-reverse;
  align-items: center;
  gap: 3px;
}

.profile-stats > div + div {
  border-inline-start: 1px solid var(--line);
}

.profile-stats dt {
  color: var(--muted);
  font-size: 13px;
}

.profile-stats dd {
  margin: 0;
  color: var(--ink);
  font-size: 19px;
  font-weight: 700;
}

.profile-actions {
  gap: 10px;
}

.profile-actions .el-button + .el-button {
  margin-left: 0;
}

.profile-message-button:hover,
.profile-message-button:focus {
  border-color: var(--muted);
  background: var(--paper);
  color: var(--ink);
}

.profile-main {
  grid-area: articles;
  min-width: 0;
}

.profile-main h2 {
  margin: 0 0 16px;
  color: var(--ink);
  font: 700 clamp(23px, 3vw, 29px)/1.3 var(--heading);
}

.profile-articles {
  min-height: 160px;
}

.profile-posts,
.profile-post-meta {
  margin: 0;
  padding: 0;
  list-style: none;
}

.profile-posts {
  display: grid;
  gap: 14px;
}

.profile-post {
  display: grid;
  gap: 16px;
  align-items: start;
  padding: clamp(16px, 2.4vw, 24px);
}

.profile-post.has-cover {
  grid-template-columns: minmax(0, 1fr) clamp(100px, 23%, 175px);
}

.profile-post-body {
  min-width: 0;
  overflow-wrap: anywhere;
}

.profile-post-title {
  margin: 0;
  color: var(--ink);
  font: 700 clamp(18px, 2vw, 23px)/1.4 var(--heading);
}

.profile-post-title a {
  color: inherit;
}

.profile-post-title a:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.profile-post-summary {
  display: -webkit-box;
  overflow: hidden;
  margin: 8px 0 0;
  color: var(--muted);
  line-height: 1.65;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.profile-post-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 12px;
  margin-top: 12px;
  color: var(--muted);
  font-size: 13px;
}

.profile-post-meta i {
  margin-right: 4px;
}

.profile-post-cover {
  display: block;
  min-width: 0;
  overflow: hidden;
  border-radius: var(--portal-radius);
  aspect-ratio: 4 / 3;
}

.profile-post-cover .el-image {
  display: block;
  width: 100%;
  height: 100%;
}

.profile-cover-fallback {
  display: grid;
  height: 100%;
  place-items: center;
  background: var(--paper);
  color: var(--muted);
  font-size: 22px;
}

.profile-pagination {
  margin-top: 16px;
}

.profile-pagination .el-pagination {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px;
  padding: 0;
}

.profile-ranking {
  grid-area: ranking;
  min-width: 0;
}

@media (max-width: 860px) {
  .profile-page {
    grid-template-columns: minmax(0, 1fr);
    grid-template-rows: auto;
    grid-template-areas: "author" "articles" "ranking";
    gap: 20px;
  }
}

@media (max-width: 480px) {
  .profile-post.has-cover {
    grid-template-columns: minmax(0, 1fr) 76px;
    gap: 12px;
  }
  .profile-pagination .el-pagination {
    justify-content: center;
  }
}
</style>
