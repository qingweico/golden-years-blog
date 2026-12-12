<template>
  <div>
    <div class="container portal-collection">

      <h1 class="portal-collection-title">归档</h1>

      <div class="portal-collection-grid">
        <div class="portal-collection-filter">
          <div class="block">
            <div class="portal-collection-order">
              <el-switch
                  v-model="newestFirst"
                  aria-label="按归档月份倒序"
                  active-text="倒序"
                  inactive-text="正序"
                  active-color="#000000"
                  inactive-color="#909399"
              ></el-switch>
            </div>
            <el-timeline>
              <el-timeline-item v-for="month in orderedMonths" hide-timestamp :key="month">
                <button
                    type="button"
                    @click="clickTime(month)"
                    class="portal-filter-button"
                    :aria-pressed="month === selectContent"
                >{{ month }}</button>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>

        <div class="portal-collection-results">
          <div class="block">
            <el-empty v-if="!userId" description="登录后查看自己的文章归档" />
            <p v-else-if="monthsLoading || articlesLoading" class="archive-status" role="status">正在加载归档…</p>
            <el-empty v-else-if="loadFailed" description="归档加载失败">
              <el-button size="small" @click="retryArchive">重新加载</el-button>
            </el-empty>
            <el-empty v-else-if="!itemByDate.length" description="暂无归档文章" />
            <el-timeline v-else>
              <el-timeline-item
                  v-for="item in itemByDate"
                  :key="item.articleId"
                  :timestamp="item.createTime"
                  placement="top">
                <el-card>
                  <div class="archive-article-heading">
                    <h2>
                      <button type="button" class="portal-article-title" @click="goToList(item)">{{ item.title }}</button>
                    </h2>
                    <span
                        v-if="getBlogCategoryNameById(item.categoryId)"
                        class="category-cloud-label archive-article-category"
                        :title="getBlogCategoryNameById(item.categoryId)"
                    >{{ getBlogCategoryNameById(item.categoryId) }}</span>
                  </div>
                  <el-tag
                      class="elTag"
                      v-for="tag in item.tagList"
                      v-if="tag != null"
                      :key="tag.id"
                      type="warning"
                  >{{ tag.name }}
                  </el-tag>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>

          <div v-if="records > pageSize" class="portal-collection-pagination">
            <el-pagination
                @current-change="handleCurrentChange"
                :current-page="currentPage"
                :page-size="pageSize"
                :pager-count="5"
                layout="prev, pager, next"
                :total="records">
            </el-pagination>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>
<script>
import {getBlogByTime, getArchiveTimeList, getBlogCategory} from "@/api";
import {mapGetters} from "vuex";

export default {
  data() {
    return {
      selectContent: "",
      newestFirst: true,
      months: [],
      categoryList: [],
      itemByDate: [],
      currentPage: 1,
      pageSize: 5,
      records: 0,
      articleRequestId: 0,
      monthRequestId: 0,
      monthsLoading: false,
      articlesLoading: false,
      loadFailed: false
    };
  },
  computed: {
    ...mapGetters(["getUserInfo", "getUserLoginState"]),
    userId() {
      return this.getUserLoginState && this.getUserInfo ? this.getUserInfo.id : "";
    },
    orderedMonths() {
      return this.newestFirst ? this.months : this.months.slice().reverse();
    }
  },
  watch: {
    userId: {
      immediate: true,
      handler(userId) {
        this.articleRequestId++;
        this.monthRequestId++;
        this.monthsLoading = false;
        this.articlesLoading = false;
        this.loadFailed = false;
        this.months = [];
        this.selectContent = "";
        this.itemByDate = [];
        this.currentPage = 1;
        this.records = 0;
        if (userId) this.loadMonths(userId);
      }
    }
  },
  async created() {
    try {
      const {data} = await getBlogCategory();
      this.categoryList = Array.isArray(data) ? data : [];
    } catch {
      this.categoryList = [];
    }
  },
  methods: {
    async loadMonths(userId) {
      const requestId = ++this.monthRequestId;
      this.monthsLoading = true;
      this.loadFailed = false;
      try {
        const {data} = await getArchiveTimeList(userId);
        if (requestId !== this.monthRequestId) return;
        this.months = Array.isArray(data) ? data : [];
        if (this.orderedMonths.length) this.clickTime(this.orderedMonths[0]);
      } catch {
        if (requestId === this.monthRequestId) this.loadFailed = true;
      } finally {
        if (requestId === this.monthRequestId) this.monthsLoading = false;
      }
    },
    retryArchive() {
      if (!this.userId) return;
      if (this.selectContent) this.getArchiveArticleList();
      else this.loadMonths(this.userId);
    },
    clickTime(content) {
      if (content === this.selectContent) return;
      this.selectContent = content;
      this.currentPage = 1;
      this.records = 0;
      this.itemByDate = [];
      this.getArchiveArticleList();
    },
    async getArchiveArticleList() {
      if (!this.userId || !this.selectContent) return;
      const requestId = ++this.articleRequestId;
      this.articlesLoading = true;
      this.loadFailed = false;
      const params = new URLSearchParams({
        userId: this.userId,
        monthAndYear: this.selectContent,
        page: this.currentPage,
        pageSize: this.pageSize
      });
      try {
        const {data} = await getBlogByTime(params);
        if (requestId !== this.articleRequestId) return;
        const result = data || {};
        this.itemByDate = Array.isArray(result.rows) ? result.rows : [];
        this.records = Number(result.totalNumber == null ? result.records : result.totalNumber) || 0;
      } catch {
        if (requestId === this.articleRequestId) this.loadFailed = true;
      } finally {
        if (requestId === this.articleRequestId) this.articlesLoading = false;
      }
    },
    getBlogCategoryNameById(categoryId) {
      const category = this.categoryList.find(item => item.id === categoryId);
      return category ? category.name : "";
    },
    handleCurrentChange(val) {
      if (!this.selectContent || val === this.currentPage) return;
      this.currentPage = val;
      this.getArchiveArticleList();
    },
    //跳转到搜索详情页
    goToList(entity) {
      let routeData = this.$router.resolve({
        path: "/detail",
        query: {id: entity.articleId}
      });
      window.open(routeData.href, "_blank");
    }
  }
};
</script>

<style scoped>
.archive-status { padding: 18px; color: var(--muted); }

.archive-article-heading {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.archive-article-heading h2 {
  min-width: 0;
}

.archive-article-heading .portal-article-title {
  max-width: 100%;
  overflow-wrap: anywhere;
}

.archive-article-heading .archive-article-category {
  box-sizing: border-box;
  flex: 0 0 auto;
  max-width: 40%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
