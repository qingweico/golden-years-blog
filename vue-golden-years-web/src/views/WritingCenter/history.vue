<template>
  <section class="history-page" aria-labelledby="history-title">
    <div class="history-header">
      <h1 id="history-title">浏览历史</h1>
      <el-dropdown v-if="historyList.length" trigger="click" @command="handleCommand">
        <span class="el-dropdown-link">
          清除记录<i class="el-icon-arrow-down el-icon--right"></i>
        </span>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="all">所有时间</el-dropdown-item>
          <el-dropdown-item command="one_hour">最近一个小时</el-dropdown-item>
          <el-dropdown-item command="one_day">最近一天</el-dropdown-item>
          <el-dropdown-item command="three_day">最近三天</el-dropdown-item>
          <el-dropdown-item command="one_week">最近一周</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>

    <div v-if="historyList.length" class="history-list">
      <el-card v-for="history in historyList" :key="history.id" shadow="hover">
        <div class="history-card-heading">
          <button v-if="history.articleName" type="button" class="history-article-link"
                  @click="goToDetail(history.articleId)">{{ history.articleName }}</button>
          <span v-else>文章已不可用</span>
          <time v-if="history.browseTime">{{ history.browseTime }}</time>
        </div>
        <div v-if="history.articleName" class="history-card-details">
          <router-link v-if="history.articleAuthorId" class="history-author"
                       :to="{path: '/homepage', query: {id: history.articleAuthorId}}">
            <el-avatar :src="history.articleAuthorFace" :size="28"/>
            <span>{{ history.articleAuthorName || '查看作者' }}</span>
          </router-link>
          <div class="history-counts">
            <span>{{ history.articleReadCounts || 0 }} 阅读</span>
            <span>{{ history.articleCollectCounts || 0 }} 收藏</span>
            <span>{{ history.articleStarCounts || 0 }} 点赞</span>
            <span>{{ history.articleCommentCounts || 0 }} 评论</span>
          </div>
        </div>
      </el-card>
    </div>
    <el-empty v-else :description="emptyText"/>

    <div v-if="total > 0" class="history-pagination">
      <el-pagination
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-size="pageSize"
          layout="total, prev, pager, next, jumper"
          :total="total">
      </el-pagination>
    </div>
  </section>
</template>

<script>
import {deleteHistory, getHistoryList} from "@/api/center";
import {mapGetters} from "vuex";

const deleteModels = {all: null, one_hour: 0, one_day: 1, three_day: 2, one_week: 3};

export default {
  data() {
    return {
      historyList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      loading: false,
      loadFailed: false,
      requestId: 0
    };
  },
  computed: {
    ...mapGetters(["getUserInfo", "getUserLoginState"]),
    userId() {
      return this.getUserLoginState && this.getUserInfo ? this.getUserInfo.id : "";
    },
    emptyText() {
      if (!this.userId || this.loading) return "正在加载浏览历史";
      return this.loadFailed ? "浏览历史加载失败" : "暂无浏览历史";
    }
  },
  watch: {
    userId: {
      immediate: true,
      handler(userId) {
        this.requestId++;
        this.historyList = [];
        this.currentPage = 1;
        this.total = 0;
        this.loading = false;
        this.loadFailed = false;
        if (userId) this.getHistoryList();
      }
    }
  },
  methods: {
    async getHistoryList() {
      if (!this.userId) return;
      const requestId = ++this.requestId;
      const params = new URLSearchParams({
        userId: this.userId,
        pageNum: this.currentPage,
        pageSize: this.pageSize
      });
      this.loading = true;
      this.loadFailed = false;
      try {
        const {data} = await getHistoryList(params);
        if (requestId !== this.requestId) return;
        const page = data || {};
        this.historyList = Array.isArray(page.rows) ? page.rows : [];
        this.total = Number(page.totalNumber == null ? page.records : page.totalNumber) || 0;
      } catch {
        if (requestId !== this.requestId) return;
        this.historyList = [];
        this.total = 0;
        this.loadFailed = true;
      } finally {
        if (requestId === this.requestId) this.loading = false;
      }
    },
    handleCurrentChange(val) {
      if (val === this.currentPage) return;
      this.currentPage = val;
      this.getHistoryList();
    },
    goToDetail(articleId) {
      const routeData = this.$router.resolve({
        path: "/detail",
        query: {id: articleId}
      });
      window.open(routeData.href, '_blank');
    },
    async handleCommand(command) {
      const userId = this.userId;
      const deleteModel = deleteModels[command];
      if (!userId || deleteModel === undefined) return;
      try {
        const response = await deleteHistory({userId, deleteModel});
        if (userId !== this.userId) return;
        this.$message.success(response.msg);
        this.currentPage = 1;
        this.getHistoryList();
      } catch {
        // 请求拦截器已显示错误信息。
      }
    }
  }
};
</script>

<style scoped>
.history-page {
  box-sizing: border-box;
  min-width: 0;
  padding: clamp(14px, 2.5vw, 26px);
  border: 1px solid var(--line);
  border-radius: 14px;
  background: var(--surface);
}

.history-header,
.history-card-heading,
.history-card-details,
.history-author,
.history-counts {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px 14px;
}

.history-header,
.history-card-heading {
  justify-content: space-between;
}

.history-header h1 {
  margin: 0;
  color: var(--ink);
  font: 700 22px/1.35 var(--heading);
}

.history-list {
  display: grid;
  gap: 10px;
  margin-top: 16px;
}

.history-article-link {
  min-width: 0;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--ink);
  font: 700 16px/1.5 var(--heading);
  text-align: left;
  overflow-wrap: anywhere;
}

.history-article-link:hover {
  text-decoration: underline;
}

.history-card-details {
  margin-top: 10px;
}

.history-card-heading time,
.history-counts {
  color: var(--muted);
  font-size: 13px;
}

.history-article-link,
.el-dropdown-link {
  cursor: pointer;
}

.history-pagination {
  margin-top: 16px;
}

.history-pagination .el-pagination {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px;
  padding: 0;
}
</style>
